package com.lavage.app.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "admin_id", unique = true)
    private User admin;

    private LocalDate startDate;
    private LocalDate endDate;
    private String planName;
    private Double price;
    private String status; // ACTIVE, EXPIRED, SUSPENDED, PENDING, ONHOLD

    public Subscription(User admin, LocalDate startDate, LocalDate endDate,
                        String planName, Double price, String status) {
        this.admin = admin;
        this.startDate = startDate;
        this.endDate = endDate;
        this.planName = planName;
        this.price = price;
        this.status = status;
    }
}
