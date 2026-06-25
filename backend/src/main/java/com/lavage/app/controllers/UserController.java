package com.lavage.app.controllers;

import com.lavage.app.payload.request.PasswordChangeRequest;
import com.lavage.app.payload.request.ProfileUpdateRequest;
import com.lavage.app.payload.request.VehicleRequest;
import com.lavage.app.payload.response.MessageResponse;
import com.lavage.app.payload.response.UserProfileResponse;
import com.lavage.app.payload.response.VehicleResponse;
import com.lavage.app.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<UserProfileResponse> getUserProfile() {
        return ResponseEntity.ok(userService.getUserProfile());
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        userService.updateProfile(request);
        return ResponseEntity.ok(new MessageResponse("Profile updated successfully!"));
    }

    @PutMapping("/password")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        try {
            userService.changePassword(request);
            return ResponseEntity.ok(new MessageResponse("Password changed successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/vehicles")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<VehicleResponse>> getVehicles() {
        return ResponseEntity.ok(userService.getVehicles());
    }

    @PostMapping("/vehicles")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> addVehicle(@Valid @RequestBody VehicleRequest request) {
        try {
            VehicleResponse response = userService.addVehicle(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/vehicles/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        try {
            VehicleResponse response = userService.updateVehicle(id, request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/vehicles/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long id) {
        try {
            userService.deleteVehicle(id);
            return ResponseEntity.ok(new MessageResponse("Vehicle deleted successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/vehicles/{id}/default")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> setDefaultVehicle(@PathVariable Long id) {
        try {
            userService.setDefaultVehicle(id);
            return ResponseEntity.ok(new MessageResponse("Default vehicle updated successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
