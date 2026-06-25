package com.lavage.app.controllers;

import com.lavage.app.services.ReferralService;
import com.lavage.app.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/referral")
public class ReferralController {

    @Autowired
    ReferralService referralService;

    @GetMapping("/code")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, String>> getReferralCode(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String code = referralService.generateReferralCode(userDetails.getId());
        Map<String, String> response = new HashMap<>();
        response.put("code", code);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/generate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, String>> generateCode(Authentication authentication) {
        return getReferralCode(authentication);
    }

    @PostMapping("/apply/{code}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, String>> applyCode(Authentication authentication, @PathVariable String code) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        boolean success = referralService.applyReferralCode(userDetails.getId(), code);
        Map<String, String> response = new HashMap<>();
        if (success) {
            response.put("message", "Code appliqué avec succès ! Vous avez gagné des points.");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Code de parrainage invalide ou déjà utilisé.");
            return ResponseEntity.badRequest().body(response);
        }
    }
}
