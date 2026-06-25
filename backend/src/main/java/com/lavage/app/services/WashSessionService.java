package com.lavage.app.services;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.WashSession;
import com.lavage.app.models.WashType;
import com.lavage.app.models.User;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.UserRepository;
import com.lavage.app.repository.WashSessionRepository;
import com.lavage.app.repository.WashTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class WashSessionService {

    @Autowired
    WashSessionRepository washSessionRepository;

    @Autowired
    CarWashRepository carWashRepository;

    @Autowired
    WashTypeRepository washTypeRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    LoyaltyService loyaltyService;

    @Transactional
    public WashSession createAnonymousSession(Long carWashId, Long washTypeId, String licensePlate, String guestName) {
        return createSession(carWashId, washTypeId, licensePlate, guestName, null, true);
    }

    @Transactional
    public WashSession createSession(Long carWashId, Long washTypeId, String licensePlate, String guestName, Long userId, boolean isAnonymous) {
        CarWash carWash = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Car wash introuvable"));
        
        WashType washType = washTypeRepository.findById(washTypeId)
                .orElseThrow(() -> new RuntimeException("Type de lavage introuvable"));

        WashSession session = new WashSession(carWash, washType, isAnonymous, "IN_PROGRESS", washType.getPrice());
        session.setLicensePlate(licensePlate);
        session.setGuestName(guestName);
        
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            session.setUser(user);
        }
        
        return washSessionRepository.save(session);
    }

    @Transactional
    public WashSession completeSession(Long sessionId) {
        WashSession session = washSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));
        
        session.setStatus("COMPLETED");
        session.setDepartureTime(LocalDateTime.now());
        
        // Award points if user is linked
        if (session.getUser() != null) {
            int points = loyaltyService.calculatePoints(session.getPriceApplied());
            loyaltyService.addPoints(session.getUser().getId(), points, "Lavage effectué", session.getId().toString());
        }
        
        return washSessionRepository.save(session);
    }
}
