package com.lavage.app.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "daily_cash_reports")
@Getter
@Setter
@NoArgsConstructor
public class DailyCashReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_wash_id", nullable = false)
    private CarWash carWash;

    @Column(nullable = false)
    private LocalDate reportDate;

    @Column(nullable = false)
    private Double totalRevenue;

    @Column(nullable = false)
    private Double totalExpenses;

    @Column(nullable = false)
    private Double netProfit;

    public DailyCashReport(CarWash carWash, LocalDate reportDate, Double totalRevenue, Double totalExpenses, Double netProfit) {
        this.carWash = carWash;
        this.reportDate = reportDate;
        this.totalRevenue = totalRevenue;
        this.totalExpenses = totalExpenses;
        this.netProfit = netProfit;
    }
}
