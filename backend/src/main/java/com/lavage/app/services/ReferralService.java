package com.lavage.app.services;

import com.lavage.app.models.User;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ReferralService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    LoyaltyService loyaltyService;

    @Autowired
    BadgeService badgeService;

    @Transactional
    public String generateReferralCode(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));
        
        if (user.getReferralCode() == null || user.getReferralCode().isEmpty()) {
            String code = "WASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            user.setReferralCode(code);
            userRepository.save(user);
        }
        return user.getReferralCode();
    }

    @Transactional
    public boolean applyReferralCode(Long newUserId, String code) {
        if (code == null || code.isEmpty()) return false;

        User newUser = userRepository.findById(newUserId).orElse(null);
        User referrer = userRepository.findByReferralCode(code).orElse(null);

        if (newUser == null || referrer == null || newUser.getId().equals(referrer.getId())) {
            return false;
        }

        // Attribution des points (ex: 50 points chacun)
        loyaltyService.addPoints(referrer.getId(), 50, "Parrainage réussi pour un nouvel utilisateur", newUserId.toString());
        loyaltyService.addPoints(newUser.getId(), 50, "Cadeau de bienvenue via code parrain", referrer.getId().toString());

        // Check badge Ambassadeur
        badgeService.checkAndAssignBadges(referrer.getId());

        return true;
    }
}
