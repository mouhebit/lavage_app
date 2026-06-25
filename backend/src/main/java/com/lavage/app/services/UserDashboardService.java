package com.lavage.app.services;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.Shift;
import com.lavage.app.models.WashSession;
import com.lavage.app.payload.response.CarWashAvailabilityResponse;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.ShiftRepository;
import com.lavage.app.repository.WashSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDashboardService {

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private WashSessionRepository washSessionRepository;

    @Autowired
    private ShiftRepository shiftRepository;

    public List<CarWashAvailabilityResponse> getCarWashesAvailability() {
        List<CarWash> activeCarWashes = carWashRepository.findAll().stream()
                .filter(cw -> "ACTIVE".equals(cw.getStatus()))
                .collect(Collectors.toList());
        LocalTime nowTime = LocalTime.now();
        LocalDateTime nowDateTime = LocalDateTime.now();

        return activeCarWashes.stream().map(cw -> {
            boolean isOpen = true;
            if (cw.getOpeningTime() != null && cw.getClosingTime() != null) {
                isOpen = !nowTime.isBefore(cw.getOpeningTime()) && !nowTime.isAfter(cw.getClosingTime());
            }

            String dayOfWeekFr = getDayOfWeekInFrench(java.time.LocalDate.now());
            int capacity = cw.getStaffPerDay() != null && cw.getStaffPerDay().containsKey(dayOfWeekFr)
                    ? cw.getStaffPerDay().get(dayOfWeekFr)
                    : (cw.getSimultaneousCapacity() != null ? cw.getSimultaneousCapacity() : 1);
            
            List<WashSession> activeSessions = washSessionRepository.findActiveQueueSessions(cw.getId());
            List<WashSession> occupyingSessions = activeSessions.stream()
                    .filter(s -> !"READY".equalsIgnoreCase(s.getStatus()))
                    .collect(Collectors.toList());
            long currentActive = occupyingSessions.size();
            
            String occupancyStatus = "LOW";
            if (!isOpen) {
                occupancyStatus = "CLOSED";
            } else {
                double occupancy = (double) currentActive / capacity;
                if (occupancy >= 1.0) occupancyStatus = "FULL";
                else if (occupancy >= 0.7) occupancyStatus = "HIGH";
                else if (occupancy >= 0.3) occupancyStatus = "MEDIUM";
            }

            Integer waitTime = 0;
            if (isOpen && occupancyStatus.equals("FULL")) {
                waitTime = activeSessions.stream()
                        .map(s -> {
                            int duration = (s.getWashType() != null) ? s.getWashType().getEstimatedDuration() : 30;
                            LocalDateTime estimatedEnd = s.getArrivalTime().plusMinutes(duration);
                            long remaining = ChronoUnit.MINUTES.between(nowDateTime, estimatedEnd);
                            return (int) Math.max(0, remaining);
                        })
                        .min(Integer::compareTo)
                        .orElse(15);
            }

            return new CarWashAvailabilityResponse(
                    cw.getId(),
                    cw.getName(),
                    cw.getAddress() != null ? cw.getAddress().getStreet() + ", " + cw.getAddress().getCity() : "N/A",
                    cw.getLatitude(),
                    cw.getLongitude(),
                    capacity,
                    currentActive,
                    occupancyStatus,
                    waitTime,
                    isOpen
            );
        }).collect(Collectors.toList());
    }

    public long getTotalCarWashes() {
        return carWashRepository.findAll().stream()
                .filter(cw -> "ACTIVE".equals(cw.getStatus()))
                .count();
    }

    public long getAvailableNowCount() {
        return getCarWashesAvailability().stream()
                .filter(a -> a.getIsOpen() && !a.getOccupancyStatus().equals("FULL"))
                .count();
    }

    private String getDayOfWeekInFrench(java.time.LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case MONDAY -> "Lundi";
            case TUESDAY -> "Mardi";
            case WEDNESDAY -> "Mercredi";
            case THURSDAY -> "Jeudi";
            case FRIDAY -> "Vendredi";
            case SATURDAY -> "Samedi";
            case SUNDAY -> "Dimanche";
        };
    }
}
