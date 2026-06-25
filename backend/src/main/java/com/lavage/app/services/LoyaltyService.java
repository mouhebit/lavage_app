package com.lavage.app.services;

import com.lavage.app.models.LoyaltyTransaction;
import com.lavage.app.models.User;
import com.lavage.app.repository.LoyaltyTransactionRepository;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoyaltyService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoyaltyTransactionRepository loyaltyTransactionRepository;

    public int calculatePoints(Double amount) {
        if (amount == null || amount <= 0) return 0;
        return (int) Math.floor(amount / 10.0);
    }

    @Transactional
    public void addPoints(Long userId, Integer points, String reason, String referenceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        user.setLoyaltyPoints(user.getLoyaltyPoints() + points);
        userRepository.save(user);

        String desc = reason + (referenceId != null ? " [Ref: " + referenceId + "]" : "");
        LoyaltyTransaction transaction = new LoyaltyTransaction(user, points, desc);
        loyaltyTransactionRepository.save(transaction);
    }

    public Integer getUserPoints(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));
        return user.getLoyaltyPoints();
    }

    public List<LoyaltyTransaction> getPointsHistory(Long userId) {
        return loyaltyTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
