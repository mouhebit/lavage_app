package com.lavage.app.config;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.Subscription;
import com.lavage.app.models.User;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.SubscriptionRepository;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Ensure all car washes have a status and capacity
        List<CarWash> allStations = carWashRepository.findAll();
        boolean changed = false;
        for (CarWash cw : allStations) {
            if (cw.getStatus() == null) {
                cw.setStatus("ONHOLD");
                changed = true;
            }
            if (cw.getSimultaneousCapacity() == null) {
                cw.setSimultaneousCapacity(1);
                changed = true;
            }
        }
        if (changed) {
            carWashRepository.saveAll(allStations);
            System.out.println("✅ Database Migration: Updated existing car washes with default status and capacity.");
        }

        // Enable admins and ensure subscription
        for (CarWash cw : allStations) {
            User admin = cw.getAdmin();
            if (admin != null) {
                if (!admin.isEnabled()) {
                    admin.setEnabled(true);
                    userRepository.save(admin);
                    System.out.println("✅ Database Migration: Enabled admin " + admin.getUsername());
                }
                
                // Ensure subscription exists
                if (!subscriptionRepository.findByAdminId(admin.getId()).isPresent()) {
                    Subscription sub = new Subscription(
                        admin,
                        LocalDate.now(),
                        LocalDate.now().plusMonths(12),
                        "Premium Plan",
                        99.0,
                        "ONHOLD" // Start with ONHOLD if station is not ACTIVE
                    );
                    if ("ACTIVE".equals(cw.getStatus())) {
                        sub.setStatus("ACTIVE");
                    }
                    subscriptionRepository.save(sub);
                    System.out.println("✅ Database Migration: Created default subscription for admin " + admin.getUsername());
                }
            }
        }
    }
}
