package com.lavage.app.controllers;

import com.lavage.app.models.LoyaltyTransaction;
import com.lavage.app.repository.LoyaltyTransactionRepository;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/loyalty")
public class LoyaltyController {

    @Autowired
    LoyaltyTransactionRepository loyaltyTransactionRepository;

    @Autowired
    UserRepository userRepository;

    @GetMapping("/history/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<LoyaltyTransaction>> getLoyaltyHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(loyaltyTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @GetMapping("/points")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Integer> getMyPoints(org.springframework.security.core.Authentication authentication) {
        com.lavage.app.security.services.UserDetailsImpl userDetails = (com.lavage.app.security.services.UserDetailsImpl) authentication.getPrincipal();
        com.lavage.app.models.User user = userRepository.findById(userDetails.getId()).orElse(null);
        return ResponseEntity.ok(user != null ? user.getLoyaltyPoints() : 0);
    }
}
