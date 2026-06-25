package com.lavage.app.controllers;

import com.lavage.app.payload.request.SuperAdminCarWashRequest;
import com.lavage.app.payload.request.UpdateCarWashRequest;
import com.lavage.app.payload.request.UpdateSubscriptionRequest;
import com.lavage.app.payload.response.*;
import com.lavage.app.services.SuperAdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/superadmin")
@PreAuthorize("hasRole('SUPER_ADMIN')")   // class-level guard: ALL endpoints require SUPER_ADMIN
public class SuperAdminController {

    @Autowired
    private SuperAdminService superAdminService;

    // ── Global KPIs ──────────────────────────────────────────────────────────
    @GetMapping("/kpis")
    public ResponseEntity<PlatformKpiResponse> getPlatformKpis() {
        return ResponseEntity.ok(superAdminService.getPlatformKpis());
    }

    // ── Car Washes ───────────────────────────────────────────────────────────
    @GetMapping("/carwashes")
    public ResponseEntity<List<SuperAdminCarWashResponse>> getAllCarWashes() {
        return ResponseEntity.ok(superAdminService.getAllCarWashesWithInfo());
    }

    @PostMapping("/carwashes")
    public ResponseEntity<?> createCarWash(@Valid @RequestBody SuperAdminCarWashRequest request) {
        try {
            return ResponseEntity.ok(superAdminService.createCarWashWithAdmin(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/carwashes/{id}")
    public ResponseEntity<?> updateCarWash(@PathVariable Long id,
                                            @RequestBody UpdateCarWashRequest request) {
        try {
            return ResponseEntity.ok(superAdminService.updateCarWash(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/carwashes/{id}/suspend")
    public ResponseEntity<?> suspendCarWash(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(superAdminService.toggleCarWashStatus(id, true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/carwashes/{id}/activate")
    public ResponseEntity<?> activateCarWash(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(superAdminService.toggleCarWashStatus(id, false));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/carwashes/{id}")
    public ResponseEntity<?> deleteCarWash(@PathVariable Long id) {
        try {
            superAdminService.deleteCarWash(id);
            return ResponseEntity.ok(new MessageResponse("Station supprimée avec succès."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // ── Subscriptions ────────────────────────────────────────────────────────
    @PutMapping("/carwashes/{id}/subscription")
    public ResponseEntity<?> updateSubscription(@PathVariable Long id,
                                                  @RequestBody UpdateSubscriptionRequest request) {
        try {
            return ResponseEntity.ok(superAdminService.updateSubscription(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // ── Users ────────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryResponse>> getAllUsers() {
        return ResponseEntity.ok(superAdminService.getAllUsers());
    }

    @PatchMapping("/users/{id}/enable")
    public ResponseEntity<?> enableUser(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(superAdminService.toggleUserStatus(id, true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/users/{id}/disable")
    public ResponseEntity<?> disableUser(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(superAdminService.toggleUserStatus(id, false));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // ── Activity Logs ────────────────────────────────────────────────────────
    @GetMapping("/logs")
    public ResponseEntity<List<ActivityLogResponse>> getActivityLogs() {
        return ResponseEntity.ok(superAdminService.getActivityLogs());
    }
}
