package com.lavage.app.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "wash_sessions")
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class WashSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_wash_id", nullable = false)
    private CarWash carWash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wash_type_id")
    private WashType washType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(nullable = false)
    private Boolean isAnonymous;

    @Column
    private String guestName;

    @Column
    private String licensePlate;

    @Column(nullable = false)
    private String status; // WAITING, IN_PROGRESS, COMPLETED

    @Column(nullable = false)
    private Double priceApplied;

    @Column(nullable = false)
    private LocalDateTime arrivalTime = LocalDateTime.now();

    @Column
    private LocalDateTime departureTime;

    public WashSession(CarWash carWash, WashType washType, Boolean isAnonymous, String status, Double priceApplied) {
        this.carWash = carWash;
        this.washType = washType;
        this.isAnonymous = isAnonymous;
        this.status = status;
        this.priceApplied = priceApplied;
    }
}
