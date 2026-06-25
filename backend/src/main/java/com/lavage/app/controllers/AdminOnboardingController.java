package com.lavage.app.controllers;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.User;
import com.lavage.app.models.WashType;
import com.lavage.app.models.Subscription;
import com.lavage.app.models.Shift;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.SubscriptionRepository;
import com.lavage.app.repository.UserRepository;
import com.lavage.app.repository.WashTypeRepository;
import com.lavage.app.repository.ShiftRepository;
import com.lavage.app.repository.WashSessionRepository;
import com.lavage.app.repository.BookingRepository;
import com.lavage.app.payload.response.MessageResponse;
import com.lavage.app.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/onboarding")
public class AdminOnboardingController {

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private ShiftRepository shiftRepository;

    @Autowired
    private WashTypeRepository washTypeRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private WashSessionRepository washSessionRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping("/stations")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> getOnboardingStations() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<CarWash> stations = carWashRepository.findByAdminId(userDetails.getId());
        
        // Check if admin has any station not ACTIVE
        List<CarWash> onboardingStations = stations.stream()
                .filter(s -> !"ACTIVE".equals(s.getStatus()))
                .collect(Collectors.toList());
        
        // Return nothing if subscription is already ACTIVE and all stations are ACTIVE
        Subscription sub = subscriptionRepository.findByAdminId(userDetails.getId()).orElse(null);
        if (sub != null && "ACTIVE".equals(sub.getStatus()) && onboardingStations.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        
        return ResponseEntity.ok(onboardingStations.stream().map(s -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", s.getId());
            map.put("name", s.getName());
            map.put("status", s.getStatus());
            return map;
        }).collect(Collectors.toList()));
    }

    @PostMapping("/configure/{id}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> configureStation(@PathVariable Long id, @RequestBody OnboardingConfigRequest config) {
        try {
            UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            CarWash carWash = carWashRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Station non trouvée"));

            if (!carWash.getAdmin().getId().equals(userDetails.getId())) {
                return ResponseEntity.status(403).body("Accès refusé");
            }

            // Determine a single simultaneous capacity to store as fallback
            int defaultCapacity = 1;
            if (config.getStaffPerDay() != null && !config.getStaffPerDay().isEmpty()) {
                defaultCapacity = config.getStaffPerDay().values().stream()
                        .mapToInt(Integer::intValue)
                        .max().orElse(1);
            }
            carWash.setSimultaneousCapacity(defaultCapacity);
            
            try {
                String opTime = config.getOpeningTime();
                if (opTime != null && opTime.length() == 5) {
                    carWash.setOpeningTime(LocalTime.parse(opTime));
                } else if (opTime != null && opTime.length() == 4) {
                    carWash.setOpeningTime(LocalTime.parse("0" + opTime));
                }

                String clTime = config.getClosingTime();
                if (clTime != null && clTime.length() == 5) {
                    carWash.setClosingTime(LocalTime.parse(clTime));
                } else if (clTime != null && clTime.length() == 4) {
                    carWash.setClosingTime(LocalTime.parse("0" + clTime));
                }
            } catch (Exception e) {
                System.err.println("Error parsing time: " + e.getMessage());
                return ResponseEntity.badRequest().body(new MessageResponse("Format d'heure invalide: " + e.getMessage()));
            }

            // Important: Handle Map properly
            if (carWash.getStaffPerDay() == null) {
                carWash.setStaffPerDay(new java.util.HashMap<>());
            }
            carWash.getStaffPerDay().clear();
            if (config.getStaffPerDay() != null) {
                carWash.getStaffPerDay().putAll(config.getStaffPerDay());
            }
            
            carWash.setStatus("ACTIVE");
            carWashRepository.save(carWash);

            // Update Subscription status to ACTIVE
            subscriptionRepository.findByAdminId(userDetails.getId()).ifPresent(sub -> {
                sub.setStatus("ACTIVE");
                subscriptionRepository.save(sub);
            });

            // Create or update default shift
            List<Shift> existingShifts = shiftRepository.findByCarWashId(carWash.getId());
            if (existingShifts.isEmpty()) {
                Shift defaultShift = new Shift(
                        "Journée",
                        carWash.getOpeningTime() != null ? carWash.getOpeningTime() : LocalTime.of(8, 0),
                        carWash.getClosingTime() != null ? carWash.getClosingTime() : LocalTime.of(19, 0),
                        defaultCapacity,
                        carWash
                );
                shiftRepository.save(defaultShift);
            } else {
                for (Shift s : existingShifts) {
                    if ("Journée".equals(s.getName())) {
                        if (carWash.getOpeningTime() != null) s.setStartTime(carWash.getOpeningTime());
                        if (carWash.getClosingTime() != null) s.setEndTime(carWash.getClosingTime());
                        s.setCapacity(defaultCapacity);
                        shiftRepository.save(s);
                    }
                }
            }

            // Save wash types (update existing, create new, delete unused)
            if (config.getWashTypes() != null) {
                List<WashType> existingWashTypes = washTypeRepository.findByCarWashId(carWash.getId());
                java.util.Set<Long> retainedIds = new java.util.HashSet<>();

                for (WashTypeRequest wt : config.getWashTypes()) {
                    if (wt.getName() == null || wt.getName().isEmpty()) continue;
                    
                    Double price = wt.getPrice() != null ? wt.getPrice() : 0.0;
                    Integer duration = wt.getEstimatedDuration() != null ? wt.getEstimatedDuration() : 30;
                    
                    // Try to match with existing wash type by name (case-insensitive)
                    WashType washType = existingWashTypes.stream()
                            .filter(existing -> existing.getName().trim().equalsIgnoreCase(wt.getName().trim()))
                            .findFirst()
                            .orElse(null);

                    if (washType != null) {
                        // Update existing wash type
                        washType.setDescription(wt.getDescription());
                        washType.setPrice(price);
                        washType.setEstimatedDuration(duration);
                        washTypeRepository.save(washType);
                        retainedIds.add(washType.getId());
                    } else {
                        // Create new wash type
                        WashType newWashType = new WashType(
                                wt.getName().trim(),
                                wt.getDescription(),
                                price,
                                duration,
                                carWash
                        );
                        washTypeRepository.save(newWashType);
                        retainedIds.add(newWashType.getId());
                    }
                }

                // Delete wash types that are not in the new configuration
                for (WashType existing : existingWashTypes) {
                    if (!retainedIds.contains(existing.getId())) {
                        washSessionRepository.clearWashTypeReferences(existing.getId());
                        bookingRepository.clearWashTypeReferences(existing.getId());
                        washTypeRepository.delete(existing);
                    }
                }
            }

            return ResponseEntity.ok(new MessageResponse("Station configurée et activée !"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erreur serveur: " + e.getMessage());
        }
    }

    public static class OnboardingConfigRequest {
        private Integer capacity;
        private String openingTime;
        private String closingTime;
        private Map<String, Integer> staffPerDay;
        private List<WashTypeRequest> washTypes;

        // Getters & Setters
        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }
        public String getOpeningTime() { return openingTime; }
        public void setOpeningTime(String openingTime) { this.openingTime = openingTime; }
        public String getClosingTime() { return closingTime; }
        public void setClosingTime(String closingTime) { this.closingTime = closingTime; }
        public Map<String, Integer> getStaffPerDay() { return staffPerDay; }
        public void setStaffPerDay(Map<String, Integer> staffPerDay) { this.staffPerDay = staffPerDay; }
        public List<WashTypeRequest> getWashTypes() { return washTypes; }
        public void setWashTypes(List<WashTypeRequest> washTypes) { this.washTypes = washTypes; }
    }

    public static class WashTypeRequest {
        private String name;
        private String description;
        private Double price;
        private Integer estimatedDuration;

        // Getters & Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
        public Integer getEstimatedDuration() { return estimatedDuration; }
        public void setEstimatedDuration(Integer estimatedDuration) { this.estimatedDuration = estimatedDuration; }
    }
}
