package com.lavage.app.services;

import com.lavage.app.models.Badge;
import com.lavage.app.models.User;
import com.lavage.app.repository.BadgeRepository;
import com.lavage.app.repository.BookingRepository;
import com.lavage.app.repository.LoyaltyTransactionRepository;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BadgeService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BadgeRepository badgeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private LoyaltyTransactionRepository loyaltyTransactionRepository;

    @Transactional
    public void checkAndAssignBadges(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        List<Badge> allBadges = badgeRepository.findAll();
        long completedWashes = bookingRepository.countByUserIdAndStatus(userId, "COMPLETED");
        
        long successfulReferrals = loyaltyTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(t -> t.getDescription().contains("Parrainage"))
                .count();

        for (Badge badge : allBadges) {
            if (user.getBadges().contains(badge)) continue;

            boolean earned = false;
            switch(badge.getName()) {
                case "Premier lavage":
                    earned = (completedWashes >= 1);
                    break;
                case "Client fidèle":
                    earned = (completedWashes >= 10);
                    break;
                case "Collectionneur":
                    earned = (user.getLoyaltyPoints() >= 50);
                    break;
                case "Ambassadeur":
                    earned = (successfulReferrals >= 1);
                    break;
            }

            if (earned) {
                user.getBadges().add(badge);
            }
        }
        userRepository.save(user);
    }
}
