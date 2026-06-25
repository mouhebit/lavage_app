package com.lavage.app.controllers;

import com.lavage.app.models.Booking;
import com.lavage.app.models.CarWash;
import com.lavage.app.models.WashSession;
import com.lavage.app.models.WashType;
import com.lavage.app.models.User;
import com.lavage.app.repository.BookingRepository;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.WashSessionRepository;
import com.lavage.app.repository.WashTypeRepository;
import com.lavage.app.repository.UserRepository;
import com.lavage.app.services.EmailService;
import com.lavage.app.services.LoyaltyService;
import com.lavage.app.security.services.UserDetailsImpl;
import com.lavage.app.payload.response.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api")
public class AdminQueueController {

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private WashSessionRepository washSessionRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private WashTypeRepository washTypeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private EmailService emailService;

    @Autowired
    private LoyaltyService loyaltyService;

    private CarWash getCarWashForLoggedInAdmin() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return carWashRepository.findByAdminId(userDetails.getId()).stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Aucune station de lavage associée à cet administrateur."));
    }

    @GetMapping("/admin/carwash/queue")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<List<Map<String, Object>>> getQueue() {
        CarWash carWash = getCarWashForLoggedInAdmin();
        List<WashSession> activeSessions = washSessionRepository.findActiveQueueSessions(carWash.getId());
        
        List<Map<String, Object>> response = activeSessions.stream().map(s -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("licensePlate", s.getLicensePlate() != null ? s.getLicensePlate() : "N/A");
            map.put("clientName", s.getIsAnonymous() ? (s.getGuestName() != null ? s.getGuestName() : "Anonyme") 
                    : (s.getUser() != null ? s.getUser().getUsername() : "Client"));
            map.put("washType", s.getWashType() != null ? s.getWashType().getName() : "Lavage");
            map.put("status", s.getStatus());
            map.put("arrivalTime", s.getArrivalTime());
            map.put("isReservation", s.getBooking() != null);
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/admin/carwash/session/{sessionId}/status")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('USER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> updateSessionStatus(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> request) {
        String newStatus = request.get("status");
        if (newStatus == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Status is required"));
        }

        WashSession session = washSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session de lavage introuvable"));

        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> 
            a.getAuthority().equals("ROLE_ADMIN_LAVAGE") || a.getAuthority().equals("ROLE_SUPER_ADMIN")
        );

        if (!isAdmin) {
            if (session.getUser() == null || !session.getUser().getId().equals(userDetails.getId())) {
                return ResponseEntity.status(403).body(new MessageResponse("Accès refusé."));
            }
            if (!"COMPLETED".equalsIgnoreCase(newStatus)) {
                return ResponseEntity.badRequest().body(new MessageResponse("Les clients ne peuvent que confirmer le retrait de leur véhicule."));
            }
        }

        // Update status
        session.setStatus(newStatus.toUpperCase());
        
        if ("COMPLETED".equalsIgnoreCase(newStatus)) {
            session.setDepartureTime(LocalDateTime.now());
            
            // Link booking to COMPLETED if exists
            if (session.getBooking() != null) {
                Booking booking = session.getBooking();
                booking.setStatus("COMPLETED");
                bookingRepository.save(booking);
            }

            // Award loyalty points
            if (session.getUser() != null) {
                int points = loyaltyService.calculatePoints(session.getPriceApplied());
                loyaltyService.addPoints(session.getUser().getId(), points, "Lavage effectué", session.getId().toString());
            }
        }

        washSessionRepository.save(session);

        // Broadcast to websocket tracking
        messagingTemplate.convertAndSend("/topic/tracking/" + sessionId, Map.of("status", newStatus.toUpperCase()));

        // Email Notification for Pickup if READY
        if ("READY".equalsIgnoreCase(newStatus) && session.getUser() != null) {
            try {
                String to = session.getUser().getEmail();
                String subject = "Votre véhicule est prêt pour le retrait !";
                String htmlContent = "<div style=\"font-family: Arial, sans-serif; padding: 20px; border: 1px solid #ddd; max-width: 600px;\">"
                        + "<h2 style=\"color: #1a73e8; text-align: center;\">Véhicule Prêt !</h2>"
                        + "<p>Bonjour <strong>" + session.getUser().getUsername() + "</strong>,</p>"
                        + "<p>Nous avons le plaisir de vous informer que votre lavage (<strong>" 
                        + (session.getWashType() != null ? session.getWashType().getName() : "Lavage standard") 
                        + "</strong>) est terminé.</p>"
                        + "<p>Votre véhicule immatriculé <strong>" + session.getLicensePlate() + "</strong> est maintenant prêt à être récupéré.</p>"
                        + "<p><strong>Station :</strong> " + session.getCarWash().getName() + "</p>"
                        + "<p><strong>Adresse :</strong> " + session.getCarWash().getAddress().getStreet() + ", " + session.getCarWash().getAddress().getCity() + "</p>"
                        + "<br>"
                        + "<p style=\"font-size: 0.9em; color: #555;\">Merci d'avoir fait confiance à WashApp !</p>"
                        + "</div>";
                emailService.sendHtmlEmail(to, subject, htmlContent);
            } catch (Exception e) {
                System.err.println("Email fail: " + e.getMessage());
            }
        }

        return ResponseEntity.ok(new MessageResponse("Statut mis à jour avec succès."));
    }

    @GetMapping("/reservations/verify/{qrCode}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> verifyReservation(@PathVariable String qrCode) {
        try {
            Long bookingId;
            if (qrCode.startsWith("washapp-booking-")) {
                bookingId = Long.parseLong(qrCode.substring("washapp-booking-".length()));
            } else {
                bookingId = Long.parseLong(qrCode);
            }

            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Réservation introuvable."));

            CarWash carWash = getCarWashForLoggedInAdmin();
            if (!booking.getCarWash().getId().equals(carWash.getId())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Cette réservation appartient à une autre station."));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("id", booking.getId());
            response.put("clientName", booking.getUser().getUsername());
            response.put("washType", booking.getWashType().getName());
            response.put("startTime", booking.getBookingDate().toString() + "T" + booking.getStartTime().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("QR Code invalide : " + e.getMessage()));
        }
    }

    @PostMapping("/admin/carwash/checkin")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> checkin(@RequestBody Map<String, Object> request) {
        CarWash carWash = getCarWashForLoggedInAdmin();
        
        // Scenario 1: Check-in from Booking/Reservation ID
        if (request.containsKey("reservationId")) {
            Long bookingId = Long.valueOf(request.get("reservationId").toString());
            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Réservation introuvable"));

            // Check if already checked in
            // Search in active wash sessions for this booking
            List<WashSession> existing = washSessionRepository.findActiveQueueSessions(carWash.getId());
            boolean alreadyCheckedIn = existing.stream().anyMatch(s -> s.getBooking() != null && s.getBooking().getId().equals(bookingId));
            if (alreadyCheckedIn) {
                return ResponseEntity.badRequest().body(new MessageResponse("Cette réservation est déjà enregistrée dans la file d'attente."));
            }

            WashSession session = new WashSession(
                    carWash,
                    booking.getWashType(),
                    false, // isAnonymous
                    "WAITING",
                    booking.getWashType().getPrice()
            );
            session.setBooking(booking);
            session.setUser(booking.getUser());
            session.setLicensePlate(booking.getVehicle() != null ? booking.getVehicle().getLicensePlate() : "N/A");
            session.setGuestName(booking.getUser().getUsername());
            session.setArrivalTime(LocalDateTime.now());

            washSessionRepository.save(session);

            // Set booking status to CONFIRMED (active session)
            booking.setStatus("CONFIRMED");
            bookingRepository.save(booking);

            return ResponseEntity.ok(new MessageResponse("Réservation enregistrée avec succès dans la file."));
        }

        // Scenario 2: Manual Check-in (Walk-in client)
        String licensePlate = (String) request.get("licensePlate");
        String clientName = (String) request.get("clientName");
        Long washTypeId = Long.valueOf(request.get("washTypeId").toString());
        
        WashType washType = washTypeRepository.findById(washTypeId)
                .orElseThrow(() -> new RuntimeException("Type de lavage introuvable"));

        WashSession session = new WashSession(
                carWash,
                washType,
                true, // isAnonymous
                "WAITING",
                washType.getPrice()
        );
        session.setLicensePlate(licensePlate);
        session.setGuestName(clientName);
        session.setArrivalTime(LocalDateTime.now());

        washSessionRepository.save(session);

        return ResponseEntity.ok(new MessageResponse("Client manuel enregistré avec succès dans la file."));
    }

    @PutMapping("/admin/carwash/queue/reorder")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> reorderQueue(@RequestBody Map<String, Object> request) {
        // Simple mock success stub for reordering priorities
        return ResponseEntity.ok(new MessageResponse("File d'attente réorganisée."));
    }
}
