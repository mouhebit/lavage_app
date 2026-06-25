package com.lavage.app.controllers;

import com.lavage.app.models.WashSession;
import com.lavage.app.services.WashSessionService;
import com.lavage.app.repository.WashSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/sessions")
public class WashSessionController {

    @Autowired
    WashSessionService washSessionService;

    @Autowired
    WashSessionRepository washSessionRepository;

    @PostMapping("/anonymous")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<WashSession> createAnonymousSession(@RequestBody Map<String, String> request) {
        Long carWashId = Long.parseLong(request.get("carWashId"));
        Long washTypeId = Long.parseLong(request.get("washTypeId"));
        String licensePlate = request.get("licensePlate");
        String guestName = request.get("guestName");
        
        return ResponseEntity.ok(washSessionService.createAnonymousSession(carWashId, washTypeId, licensePlate, guestName));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<WashSession> completeSession(@PathVariable Long id) {
        return ResponseEntity.ok(washSessionService.completeSession(id));
    }

    @GetMapping("/active/{carWashId}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<List<WashSession>> getActiveSessions(@PathVariable Long carWashId) {
        // Retourne toutes les sessions actives de la file d'attente
        return ResponseEntity.ok(washSessionRepository.findActiveQueueSessions(carWashId));
    }
}
