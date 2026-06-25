package com.lavage.app.services;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.Shift;
import com.lavage.app.models.WashSession;
import com.lavage.app.payload.response.DashboardChartResponse;
import com.lavage.app.payload.response.DashboardKpiResponse;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.OrderRepository;
import com.lavage.app.repository.ShiftRepository;
import com.lavage.app.repository.SubscriptionRepository;
import com.lavage.app.repository.WashSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired private WashSessionRepository washSessionRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private ShiftRepository shiftRepository;
    @Autowired private CarWashRepository carWashRepository;
    @Autowired private SubscriptionRepository subscriptionRepository;

    /** Retourne les lavages gérés par un admin */
    public List<Map<String, Object>> getMyCarWashes(Long adminId) {
        List<CarWash> carWashes = carWashRepository.findByAdminId(adminId);
        String subStatus = subscriptionRepository.findByAdminId(adminId)
                .map(s -> s.getStatus())
                .orElse("ONHOLD");

        return carWashes.stream().map(cw -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", cw.getId());
            m.put("name", cw.getName());
            m.put("street", cw.getAddress() != null ? cw.getAddress().getStreet() : "");
            m.put("city", cw.getAddress() != null ? cw.getAddress().getCity() : "");
            m.put("postalCode", cw.getAddress() != null ? cw.getAddress().getPostalCode() : "");
            m.put("latitude", cw.getLatitude());
            m.put("longitude", cw.getLongitude());
            m.put("status", cw.getStatus());
            m.put("subscriptionStatus", subStatus);
            m.put("openingTime", cw.getOpeningTime() != null ? cw.getOpeningTime().toString() : null);
            m.put("closingTime", cw.getClosingTime() != null ? cw.getClosingTime().toString() : null);
            m.put("simultaneousCapacity", cw.getSimultaneousCapacity());
            m.put("staffPerDay", cw.getStaffPerDay());
            return m;
        }).collect(Collectors.toList());
    }

    public DashboardKpiResponse getTodayKpis(Long carWashId) {
        LocalDate today = LocalDate.now();
        Double washRevenue = washSessionRepository.sumPriceByCarWashIdAndDate(carWashId, today);
        Double orderRevenue = orderRepository.sumTotalByCarWashIdAndDate(carWashId, today);
        double revenueToday = (washRevenue != null ? washRevenue : 0.0) + (orderRevenue != null ? orderRevenue : 0.0);
        Long processed = washSessionRepository.countCompletedByCarWashIdAndDate(carWashId, today);
        Long inProgress = washSessionRepository.countActiveByCarWashId(carWashId);
        int currentCapacity = getCurrentCapacity(carWashId);
        double occupancyRate = (currentCapacity > 0) ? (inProgress.doubleValue() / currentCapacity) * 100 : 0;
        return new DashboardKpiResponse(revenueToday, processed, inProgress, occupancyRate);
    }

    public DashboardChartResponse getRevenueEvolution(Long carWashId) {
        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            labels.add(date.getDayOfWeek().name().substring(0, 3));
            Double washRev = washSessionRepository.sumPriceByCarWashIdAndDate(carWashId, date);
            Double orderRev = orderRepository.sumTotalByCarWashIdAndDate(carWashId, date);
            data.add((washRev != null ? washRev : 0.0) + (orderRev != null ? orderRev : 0.0));
        }
        return new DashboardChartResponse(labels, data);
    }

    public DashboardChartResponse getRepartition(Long carWashId) {
        List<Map<String, Object>> repartition = washSessionRepository.getWashTypeQuantityRepartition(carWashId);
        List<String> labels = repartition.stream().map(m -> (String) m.get("name")).collect(Collectors.toList());
        List<Object> data = repartition.stream().map(m -> m.get("value")).collect(Collectors.toList());
        return new DashboardChartResponse(labels, data);
    }

    public DashboardChartResponse getPeakHours(Long carWashId) {
        List<Map<String, Object>> rawPeakHours = washSessionRepository.getPeakHours(carWashId, LocalDate.now());
        Map<Integer, Long> hourCountMap = new HashMap<>();
        for (Map<String, Object> entry : rawPeakHours) {
            Object hourObj = entry.get("hour");
            int hour = (hourObj instanceof Number) ? ((Number) hourObj).intValue() : 0;
            Long count = (Long) entry.get("count");
            hourCountMap.put(hour, count);
        }
        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        for (int h = 8; h <= 20; h++) {
            labels.add(h + "h");
            data.add(hourCountMap.getOrDefault(h, 0L));
        }
        return new DashboardChartResponse(labels, data);
    }

    /** Retourne l'historique des sessions avec filtres */
    public List<Map<String, Object>> getSessions(Long carWashId, String date, String dateFrom, String dateTo, Integer hourFrom, Integer hourTo) {
        List<WashSession> sessions;

        if (date != null && hourFrom != null && hourTo != null) {
            LocalDate d = LocalDate.parse(date);
            sessions = washSessionRepository.findByCarWashIdAndDateAndHourRange(carWashId, d, hourFrom, hourTo);
        } else if (date != null) {
            sessions = washSessionRepository.findByCarWashIdAndDate(carWashId, LocalDate.parse(date));
        } else if (dateFrom != null && dateTo != null) {
            sessions = washSessionRepository.findByCarWashIdAndDateRange(carWashId, LocalDate.parse(dateFrom), LocalDate.parse(dateTo));
        } else {
            sessions = washSessionRepository.findByCarWashIdAndDate(carWashId, LocalDate.now());
        }

        return sessions.stream().map(s -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", s.getId());
            m.put("licensePlate", s.getLicensePlate());
            m.put("guestName", s.getGuestName());
            m.put("status", s.getStatus());
            m.put("price", s.getPriceApplied());
            m.put("arrivalTime", s.getArrivalTime() != null ? s.getArrivalTime().toString() : null);
            m.put("departureTime", s.getDepartureTime() != null ? s.getDepartureTime().toString() : null);
            m.put("washType", s.getWashType() != null ? s.getWashType().getName() : "N/A");
            m.put("isAnonymous", s.getIsAnonymous());
            return m;
        }).collect(Collectors.toList());
    }

    private int getCurrentCapacity(Long carWashId) {
        LocalTime now = LocalTime.now();
        CarWash cw = carWashRepository.findById(carWashId).orElse(null);
        if (cw != null) {
            String dayOfWeekFr = getDayOfWeekInFrench(LocalDate.now());
            if (cw.getStaffPerDay() != null && cw.getStaffPerDay().containsKey(dayOfWeekFr)) {
                return cw.getStaffPerDay().get(dayOfWeekFr);
            }
        }
        
        List<Shift> shifts = shiftRepository.findByCarWashId(carWashId);
        for (Shift shift : shifts) {
            if (!now.isBefore(shift.getStartTime()) && !now.isAfter(shift.getEndTime())) {
                return shift.getCapacity();
            }
        }
        return 2;
    }

    private String getDayOfWeekInFrench(LocalDate date) {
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
