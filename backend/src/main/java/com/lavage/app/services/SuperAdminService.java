package com.lavage.app.services;

import com.lavage.app.models.*;
import com.lavage.app.payload.request.SuperAdminCarWashRequest;
import com.lavage.app.payload.request.UpdateCarWashRequest;
import com.lavage.app.payload.request.UpdateSubscriptionRequest;
import com.lavage.app.payload.response.*;
import com.lavage.app.repository.*;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SuperAdminService {

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private CarWashRepository carWashRepository;
    @Autowired private SubscriptionRepository subscriptionRepository;
    @Autowired private PasswordEncoder encoder;
    @Autowired private EmailService emailService;
    @Autowired private WashSessionRepository washSessionRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private SuperAdminActivityLogRepository activityLogRepository;
    @Autowired private BookingRepository bookingRepository;

    // ─────────────────────────────────────────────────────────────────────────
    // SCHEDULED: auto-expire subscriptions every day at midnight
    // ─────────────────────────────────────────────────────────────────────────
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoExpireSubscriptions() {
        LocalDate today = LocalDate.now();
        List<Subscription> active = subscriptionRepository.findAll().stream()
                .filter(s -> "ACTIVE".equals(s.getStatus())
                        && s.getEndDate() != null && s.getEndDate().isBefore(today))
                .collect(Collectors.toList());

        for (Subscription sub : active) {
            sub.setStatus("EXPIRED");
            subscriptionRepository.save(sub);
            // Disable the admin when subscription expires
            User admin = sub.getAdmin();
            if (admin != null) {
                admin.setEnabled(false);
                userRepository.save(admin);
            }
        }
    }

    private User getCurrentSuperAdmin() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("SuperAdmin not found"));
    }

    private void log(String action, String targetType, Long targetId, String details) {
        try {
            User admin = getCurrentSuperAdmin();
            activityLogRepository.save(new SuperAdminActivityLog(action, targetType, targetId, details, admin));
        } catch (Exception ignored) { /* don't fail main operation if log fails */ }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE: new car wash + admin account + subscription (ONHOLD)
    // ─────────────────────────────────────────────────────────────────────────
    @Transactional
    public SuperAdminCarWashResponse createCarWashWithAdmin(SuperAdminCarWashRequest request) throws MessagingException {
        // If the admin already exists (by username), we just attach the new station to them.
        User admin = userRepository.findByUsername(request.getAdminUsername()).orElse(null);
        boolean isNewAdmin = false;

        if (admin == null) {
            if (userRepository.existsByEmail(request.getAdminEmail()))
                throw new RuntimeException("Error: Email is already in use by another account!");
            
            isNewAdmin = true;
            admin = new User(request.getAdminUsername(), request.getAdminEmail(),
                    encoder.encode(request.getAdminPassword()), request.getAdminFullName());
            admin.setPhone(request.getAdminPhone());
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN_LAVAGE)
                    .orElseThrow(() -> new RuntimeException("Error: Role ADMIN_LAVAGE not found."));
            roles.add(adminRole);
            admin.setRoles(roles);
            admin.setEnabled(true); // Allow login for onboarding even if ONHOLD
            admin = userRepository.save(admin);
        }

        // 2. Create car wash
        Address address = new Address(request.getStreet(), request.getCity(), request.getPostalCode());
        CarWash carWash = new CarWash(request.getName(), address, admin);
        carWash.setLatitude(request.getLatitude());
        carWash.setLongitude(request.getLongitude());
        carWash = carWashRepository.save(carWash);

        // 3. Subscription (1 per Admin)
        Subscription subscription = subscriptionRepository.findByAdminId(admin.getId()).orElse(null);
        if (subscription == null) {
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusMonths(request.getDurationMonths() != null ? request.getDurationMonths() : 1);
            subscription = new Subscription(admin, startDate, endDate,
                    request.getPlanName(), request.getPrice(), "ONHOLD");
            subscriptionRepository.save(subscription);
        } else {
            // Existing subscription: perhaps they get a discount? 
            // We can leave the subscription as is, or update price. Let's just keep it.
        }

        // 4. Send welcome email ONLY if new admin
        if (isNewAdmin) {
            String emailContent = buildWelcomeEmail(admin, carWash, request.getAdminPassword(), subscription);
            emailService.sendHtmlEmail(admin.getEmail(), "Création de votre compte Admin WashApp", emailContent);
        }

        log("CREATE_CARWASH", "CARWASH", carWash.getId(),
                "Création de " + carWash.getName() + " pour " + admin.getUsername() + (isNewAdmin ? " (Nouvel Admin)" : " (Admin existant)"));

        return buildCarWashResponse(carWash, subscription);
    }

    public List<SuperAdminCarWashResponse> getAllCarWashesWithInfo() {
        LocalDate today = LocalDate.now();
        return carWashRepository.findAll().stream().map(cw -> {
            Subscription sub = subscriptionRepository.findByAdminId(cw.getAdmin().getId()).orElse(null);
            // Auto-expire on read (soft check)
            if (sub != null && "ACTIVE".equals(sub.getStatus())
                    && sub.getEndDate() != null && sub.getEndDate().isBefore(today)) {
                sub.setStatus("EXPIRED");
                subscriptionRepository.save(sub);
                User admin = sub.getAdmin();
                if (admin != null) {
                    admin.setEnabled(false);
                    userRepository.save(admin);
                }
            }
            return buildCarWashResponse(cw, sub);
        }).collect(Collectors.toList());
    }

    @Transactional
    public SuperAdminCarWashResponse updateCarWash(Long carWashId, UpdateCarWashRequest request) {
        CarWash cw = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Car wash not found: " + carWashId));

        if (request.getName() != null && !request.getName().isBlank()) cw.setName(request.getName());
        
        if (cw.getAddress() == null) cw.setAddress(new Address());
        if (request.getStreet() != null && !request.getStreet().isBlank()) cw.getAddress().setStreet(request.getStreet());
        if (request.getCity() != null && !request.getCity().isBlank()) cw.getAddress().setCity(request.getCity());
        if (request.getPostalCode() != null && !request.getPostalCode().isBlank()) cw.getAddress().setPostalCode(request.getPostalCode());
        
        if (request.getLatitude() != null) cw.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) cw.setLongitude(request.getLongitude());
        if (request.getNewAdminId() != null) {
            User newAdmin = userRepository.findById(request.getNewAdminId())
                    .orElseThrow(() -> new RuntimeException("User not found: " + request.getNewAdminId()));
            cw.setAdmin(newAdmin);
        }
        cw = carWashRepository.save(cw);
        log("UPDATE_CARWASH", "CARWASH", cw.getId(), "Mise à jour de " + cw.getName());

        Subscription sub = subscriptionRepository.findByAdminId(cw.getAdmin().getId()).orElse(null);
        return buildCarWashResponse(cw, sub);
    }

    @Transactional
    public SuperAdminCarWashResponse toggleCarWashStatus(Long carWashId, boolean suspend) {
        CarWash cw = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Car wash not found: " + carWashId));

        User admin = cw.getAdmin();
        Subscription sub = subscriptionRepository.findByAdminId(admin.getId()).orElseGet(() -> {
            Subscription newSub = new Subscription();
            newSub.setAdmin(admin);
            newSub.setStartDate(LocalDate.now());
            newSub.setEndDate(LocalDate.now().plusMonths(1));
            newSub.setPlanName("Basic Monthly");
            newSub.setPrice(0.0);
            newSub.setStatus("ONHOLD");
            return newSub;
        });

        sub.setStatus(suspend ? "SUSPENDED" : "ACTIVE");
        subscriptionRepository.save(sub);

        if (admin != null) {
            admin.setEnabled(!suspend);
            userRepository.save(admin);
        }

        String action = suspend ? "SUSPEND_STATION" : "ACTIVATE_STATION";
        log(action, "CARWASH", cw.getId(), (suspend ? "Suspension" : "Activation") + " de " + cw.getName() + " (et toutes les stations de l'admin)");
        return buildCarWashResponse(cw, sub);
    }

    @Transactional
    public void deleteCarWash(Long carWashId) {
        CarWash cw = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Car wash not found: " + carWashId));
        String name = cw.getName();
        // Don't necessarily delete the subscription, because the admin might have other car washes.
        // If they have no other car washes, we could delete it, but let's just leave it or handle it separately.
        carWashRepository.delete(cw);
        log("DELETE_CARWASH", "CARWASH", carWashId, "Suppression de " + name);
    }

    @Transactional
    public SuperAdminCarWashResponse updateSubscription(Long carWashId, UpdateSubscriptionRequest request) {
        CarWash cw = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Car wash not found: " + carWashId));

        User admin = cw.getAdmin();
        Subscription sub = subscriptionRepository.findByAdminId(admin.getId()).orElseGet(() -> {
            Subscription newSub = new Subscription();
            newSub.setAdmin(admin);
            newSub.setStartDate(LocalDate.now());
            newSub.setEndDate(LocalDate.now().plusMonths(1));
            newSub.setPlanName("Basic Monthly");
            newSub.setPrice(0.0);
            newSub.setStatus("ONHOLD");
            return newSub;
        });

        if (request.getPlanName() != null && !request.getPlanName().isBlank())
            sub.setPlanName(request.getPlanName());
        if (request.getPrice() != null && request.getPrice() > 0)
            sub.setPrice(request.getPrice());
        if (request.getStatus() != null && !request.getStatus().isBlank())
            sub.setStatus(request.getStatus());

        if (request.getDurationMonths() != null && request.getDurationMonths() > 0) {
            LocalDate base = (sub.getEndDate() != null && sub.getEndDate().isAfter(LocalDate.now()))
                    ? sub.getEndDate() : LocalDate.now();
            sub.setEndDate(base.plusMonths(request.getDurationMonths()));
            if (request.getStatus() == null || request.getStatus().isBlank())
                sub.setStatus("ACTIVE");
        }

        subscriptionRepository.save(sub);

        if (admin != null) {
            // Allow login if ACTIVE or ONHOLD (for configuration)
            boolean shouldBeEnabled = "ACTIVE".equals(sub.getStatus()) || "ONHOLD".equals(sub.getStatus());
            admin.setEnabled(shouldBeEnabled);
            userRepository.save(admin);
        }

        log("UPDATE_SUBSCRIPTION", "SUBSCRIPTION", sub.getId(),
                "Abo de l'admin " + admin.getUsername() + " → plan=" + sub.getPlanName()
                        + " | status=" + sub.getStatus()
                        + " | prix=" + sub.getPrice() + " DT");

        return buildCarWashResponse(cw, sub);
    }

    public PlatformKpiResponse getPlatformKpis() {
        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        List<CarWash> allCW = carWashRepository.findAll();
        List<Subscription> allSubs = subscriptionRepository.findAll();
        long totalUsers = userRepository.count();

        allSubs.forEach(s -> {
            if ("ACTIVE".equals(s.getStatus()) && s.getEndDate() != null && s.getEndDate().isBefore(today)) {
                s.setStatus("EXPIRED");
                subscriptionRepository.save(s);
            }
        });

        long active    = allSubs.stream().filter(s -> "ACTIVE".equals(s.getStatus())).count();
        long onhold    = allSubs.stream().filter(s -> "ONHOLD".equals(s.getStatus())).count();
        long suspended = allSubs.stream().filter(s -> "SUSPENDED".equals(s.getStatus())).count();
        long expired   = allSubs.stream().filter(s -> "EXPIRED".equals(s.getStatus())).count();
        long expiringSoon = allSubs.stream().filter(s ->
                "ACTIVE".equals(s.getStatus()) && s.getEndDate() != null
                && !s.getEndDate().isBefore(today) && !s.getEndDate().isAfter(in30Days)).count();

        double subRevenue = allSubs.stream()
                .filter(s -> "ACTIVE".equals(s.getStatus()) && s.getPrice() != null)
                .mapToDouble(Subscription::getPrice).sum();

        double totalToday = 0;
        double totalMonth = 0;
        
        List<PlatformKpiResponse.CarWashKpiItem> perStation = new ArrayList<>();
        Map<Long, PlatformKpiResponse.AdminSubscriptionKpiItem> adminKpiMap = new HashMap<>();

        for (CarWash cw : allCW) {
            Double washToday  = washSessionRepository.sumPriceByCarWashIdAndDate(cw.getId(), today);
            Double orderToday = orderRepository.sumTotalByCarWashIdAndDate(cw.getId(), today);
            Double washMonth  = washSessionRepository.sumPriceByCarWashIdAndMonth(cw.getId(), today.getYear(), today.getMonthValue());
            Double orderMonth = orderRepository.sumTotalByCarWashIdAndMonth(cw.getId(), today.getYear(), today.getMonthValue());
            Long sessions     = washSessionRepository.countCompletedByCarWashIdAndDate(cw.getId(), today);

            double revToday = orZero(washToday) + orZero(orderToday);
            double revMonth = orZero(washMonth) + orZero(orderMonth);
            totalToday += revToday;
            totalMonth += revMonth;

            User admin = cw.getAdmin();
            Subscription sub = admin != null ? subscriptionRepository.findByAdminId(admin.getId()).orElse(null) : null;
            
            perStation.add(new PlatformKpiResponse.CarWashKpiItem(
                    cw.getId(), cw.getName(),
                    admin != null ? admin.getUsername() : "N/A",
                    admin != null ? admin.getId() : null,
                    revToday, revMonth,
                    sessions != null ? sessions : 0,
                    sub != null ? sub.getStatus() : "NO_SUBSCRIPTION",
                    sub != null ? sub.getPlanName() : "N/A",
                    sub != null && sub.getEndDate() != null ? sub.getEndDate().format(fmt) : "N/A",
                    sub != null && sub.getPrice() != null ? sub.getPrice() : 0.0
            ));

            if (admin != null) {
                if (!adminKpiMap.containsKey(admin.getId())) {
                    adminKpiMap.put(admin.getId(), new PlatformKpiResponse.AdminSubscriptionKpiItem(
                            admin.getId(), admin.getUsername(), admin.getEmail(), admin.getFullName(),
                            1, revToday, revMonth,
                            sub != null ? sub.getStatus() : "NO_SUBSCRIPTION",
                            sub != null ? sub.getPlanName() : "N/A",
                            sub != null && sub.getEndDate() != null ? sub.getEndDate().format(fmt) : "N/A",
                            sub != null && sub.getPrice() != null ? sub.getPrice() : 0.0
                    ));
                } else {
                    PlatformKpiResponse.AdminSubscriptionKpiItem existing = adminKpiMap.get(admin.getId());
                    adminKpiMap.put(admin.getId(), new PlatformKpiResponse.AdminSubscriptionKpiItem(
                            admin.getId(), admin.getUsername(), admin.getEmail(), admin.getFullName(),
                            existing.getNumberOfStations() + 1,
                            existing.getTotalRevenueToday() + revToday,
                            existing.getTotalRevenueMonth() + revMonth,
                            existing.getSubscriptionStatus(),
                            existing.getSubscriptionPlan(),
                            existing.getSubscriptionEndDate(),
                            existing.getSubscriptionPrice()
                    ));
                }
            }
        }

        List<PlatformKpiResponse.MonthlyRevenuePoint> monthlyRevenue = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate m = today.minusMonths(i);
            Double rev = washSessionRepository.sumAllCarWashesByMonth(m.getYear(), m.getMonthValue());
            Long ses   = washSessionRepository.countAllCarWashesByMonth(m.getYear(), m.getMonthValue());
            monthlyRevenue.add(new PlatformKpiResponse.MonthlyRevenuePoint(
                    m.format(DateTimeFormatter.ofPattern("MMM yyyy")),
                    orZero(rev), ses != null ? ses : 0));
        }

        return new PlatformKpiResponse(
                "Au " + today.format(fmt),
                (long) allCW.size(), active, onhold, expiringSoon, expired, suspended,
                totalUsers, totalToday, totalMonth, subRevenue,
                perStation, new ArrayList<>(adminKpiMap.values()), monthlyRevenue);
    }

    public List<UserSummaryResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().noneMatch(r -> r.getName().name().equals("ROLE_SUPER_ADMIN")))
                .map(u -> {
                    List<String> roles = u.getRoles().stream()
                            .map(r -> r.getName().name()).collect(Collectors.toList());
                            
                    List<String> associatedCities = new ArrayList<>();
                    List<String> associatedCarWashes = new ArrayList<>();
                    
                    if (roles.contains("ROLE_ADMIN_LAVAGE")) {
                        associatedCities = u.getManagedCarWashes().stream()
                            .map(cw -> cw.getAddress() != null ? cw.getAddress().getCity() : "N/A")
                            .distinct().collect(Collectors.toList());
                    } else if (roles.contains("ROLE_USER")) {
                        associatedCarWashes = bookingRepository.findByUserId(u.getId()).stream()
                            .map(b -> b.getCarWash().getName())
                            .distinct().collect(Collectors.toList());
                    }

                    return new UserSummaryResponse(u.getId(), u.getUsername(), u.getEmail(),
                            u.getFullName(), u.getPhone(), roles, u.isEnabled(), u.getLoyaltyPoints(), associatedCities, associatedCarWashes);
                }).collect(Collectors.toList());
    }

    @Transactional
    public UserSummaryResponse toggleUserStatus(Long userId, boolean enable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        
        boolean isSuperAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName().name().equals("ROLE_SUPER_ADMIN"));
        if (isSuperAdmin) {
            throw new RuntimeException("Action non autorisée : Impossible de modifier le statut d'un compte Super Admin.");
        }

        user.setEnabled(enable);
        userRepository.save(user);
        log(enable ? "ENABLE_USER" : "DISABLE_USER", "USER", userId,
                (enable ? "Activation" : "Désactivation") + " du compte " + user.getUsername());
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name()).collect(Collectors.toList());
                
        List<String> associatedCities = new ArrayList<>();
        List<String> associatedCarWashes = new ArrayList<>();
        
        if (roles.contains("ROLE_ADMIN_LAVAGE")) {
            associatedCities = user.getManagedCarWashes().stream()
                .map(cw -> cw.getAddress() != null ? cw.getAddress().getCity() : "N/A")
                .distinct().collect(Collectors.toList());
        } else if (roles.contains("ROLE_USER")) {
            associatedCarWashes = bookingRepository.findByUserId(user.getId()).stream()
                .map(b -> b.getCarWash().getName())
                .distinct().collect(Collectors.toList());
        }

        return new UserSummaryResponse(user.getId(), user.getUsername(), user.getEmail(),
                user.getFullName(), user.getPhone(), roles, user.isEnabled(), user.getLoyaltyPoints(), associatedCities, associatedCarWashes);
    }

    public List<ActivityLogResponse> getActivityLogs() {
        return activityLogRepository.findTop50ByOrderByPerformedAtDesc().stream()
                .map(l -> new ActivityLogResponse(
                        l.getId(), l.getAction(), l.getTargetType(), l.getTargetId(),
                        l.getDetails(), l.getPerformedAt(),
                        l.getPerformedBy() != null ? l.getPerformedBy().getUsername() : "system"))
                .collect(Collectors.toList());
    }

    private double orZero(Double v) { return v != null ? v : 0.0; }

    private SuperAdminCarWashResponse buildCarWashResponse(CarWash cw, Subscription sub) {
        return new SuperAdminCarWashResponse(
                cw.getId(), cw.getName(), 
                cw.getAddress() != null ? cw.getAddress().getStreet() : "N/A",
                cw.getAddress() != null ? cw.getAddress().getCity() : "N/A",
                cw.getAddress() != null ? cw.getAddress().getPostalCode() : "N/A",
                cw.getAdmin() != null ? cw.getAdmin().getUsername() : "N/A",
                cw.getAdmin() != null ? cw.getAdmin().getEmail() : "N/A",
                sub != null ? sub.getStatus() : "NO_SUBSCRIPTION",
                sub != null ? sub.getEndDate() : null,
                sub != null ? sub.getPlanName() : "N/A",
                sub != null ? sub.getPrice() : 0.0,
                sub != null ? sub.getStartDate() : null
        );
    }

    private String buildWelcomeEmail(User admin, CarWash cw, String rawPassword, Subscription sub) {
        return "<div style='font-family:sans-serif;max-width:600px;margin:auto;border:1px solid #e0e0e0;border-radius:8px;overflow:hidden'>"
                + "<div style='background:#1976d2;padding:20px;text-align:center'><h2 style='color:white;margin:0'>Bienvenue sur WashApp !</h2></div>"
                + "<div style='padding:30px'>"
                + "<p>Bonjour <strong>" + admin.getFullName() + "</strong>,</p>"
                + "<p>Votre station <strong>" + cw.getName() + "</strong> a été créée. Votre abonnement est en attente d'activation (<strong>ONHOLD</strong>).</p>"
                + "<table style='width:100%;background:#f5f5f5;border-radius:6px;border-collapse:collapse'>"
                + "<tr><td style='padding:10px'><strong>Identifiant</strong></td><td style='padding:10px'>" + admin.getUsername() + "</td></tr>"
                + "<tr><td style='padding:10px'><strong>Mot de passe</strong></td><td style='padding:10px'>" + rawPassword + "</td></tr>"
                + "<tr><td style='padding:10px'><strong>Plan</strong></td><td style='padding:10px'>" + sub.getPlanName() + "</td></tr>"
                + "<tr><td style='padding:10px'><strong>Frais</strong></td><td style='padding:10px'>" + sub.getPrice() + " DT</td></tr>"
                + "<tr><td style='padding:10px'><strong>Validité prévue</strong></td><td style='padding:10px'>jusqu'au " + sub.getEndDate() + "</td></tr>"
                + "</table>"
                + "<p style='margin-top:20px;color:#666'>Votre accès sera activé dès que votre abonnement sera validé par le Super Admin.</p>"
                + "</div></div>";
    }
}
