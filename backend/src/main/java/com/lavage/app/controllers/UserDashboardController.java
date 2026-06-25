package com.lavage.app.controllers;

import com.lavage.app.payload.response.CarWashAvailabilityResponse;
import com.lavage.app.services.UserDashboardService;
import com.lavage.app.models.WashSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user/dashboard")
public class UserDashboardController {

    @Autowired
    private UserDashboardService userDashboardService;

    @Autowired
    private com.lavage.app.repository.WashSessionRepository washSessionRepository;

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCarWashes", userDashboardService.getTotalCarWashes());
        stats.put("availableNow", userDashboardService.getAvailableNowCount());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/availability")
    public ResponseEntity<List<CarWashAvailabilityResponse>> getAvailability() {
        return ResponseEntity.ok(userDashboardService.getCarWashesAvailability());
    }

    @GetMapping("/active-sessions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getActiveSessions() {
        com.lavage.app.security.services.UserDetailsImpl userDetails = (com.lavage.app.security.services.UserDetailsImpl) org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<WashSession> active = washSessionRepository.findActiveSessionsByUser(userDetails.getId());
        
        List<Map<String, Object>> response = active.stream().map(s -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("carWashName", s.getCarWash().getName());
            map.put("washTypeName", s.getWashType() != null ? s.getWashType().getName() : "Lavage");
            map.put("status", s.getStatus());
            map.put("licensePlate", s.getLicensePlate() != null ? s.getLicensePlate() : "N/A");
            map.put("arrivalTime", s.getArrivalTime());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/session/{sessionId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getSessionDetails(@PathVariable Long sessionId) {
        WashSession session = washSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session de lavage introuvable"));
        
        com.lavage.app.security.services.UserDetailsImpl userDetails = (com.lavage.app.security.services.UserDetailsImpl) org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> 
            a.getAuthority().equals("ROLE_ADMIN_LAVAGE") || a.getAuthority().equals("ROLE_SUPER_ADMIN")
        );
        
        if (!isAdmin && (session.getUser() == null || !session.getUser().getId().equals(userDetails.getId()))) {
            return ResponseEntity.status(403).body(new com.lavage.app.payload.response.MessageResponse("Accès refusé."));
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", session.getId());
        map.put("carWashName", session.getCarWash().getName());
        map.put("washTypeName", session.getWashType() != null ? session.getWashType().getName() : "Lavage");
        map.put("status", session.getStatus());
        map.put("licensePlate", session.getLicensePlate() != null ? session.getLicensePlate() : "N/A");
        map.put("arrivalTime", session.getArrivalTime());
        return ResponseEntity.ok(map);
    }
}
