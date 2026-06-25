package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PlatformKpiResponse {
    private String reportDate;                      // date affichée dans le dashboard
    private long totalCarWashes;
    private long activeSubscriptions;
    private long onholdSubscriptions;
    private long expiringSoonSubscriptions;         // expire dans <= 30 jours
    private long expiredSubscriptions;
    private long suspendedStations;
    private long totalUsers;
    private double totalPlatformRevenueToday;       // CA du jour toutes stations
    private double totalPlatformRevenueMonth;       // CA du mois en cours
    private double totalSubscriptionRevenue;        // somme des prix des abos actifs
    private List<CarWashKpiItem> perStationKpis;
    private List<AdminSubscriptionKpiItem> perAdminKpis;
    private List<MonthlyRevenuePoint> monthlyRevenue; // 6 derniers mois pour graphe

    @Getter
    @AllArgsConstructor
    public static class AdminSubscriptionKpiItem {
        private Long adminId;
        private String adminUsername;
        private String adminEmail;
        private String adminFullName;
        private int numberOfStations;
        private double totalRevenueToday;
        private double totalRevenueMonth;
        private String subscriptionStatus;
        private String subscriptionPlan;
        private String subscriptionEndDate;
        private double subscriptionPrice;
    }

    @Getter
    @AllArgsConstructor
    public static class CarWashKpiItem {
        private Long id;
        private String name;
        private String adminUsername;
        private Long adminId;
        private double revenueToday;
        private double revenueMonth;
        private long sessionsToday;
        private String subscriptionStatus;
        private String subscriptionPlan;
        private String subscriptionEndDate;
        private double subscriptionPrice;
    }

    @Getter
    @AllArgsConstructor
    public static class MonthlyRevenuePoint {
        private String month;   // ex: "2026-04"
        private double revenue;
        private long sessions;
    }
}
