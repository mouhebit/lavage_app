package com.lavage.app.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "car_washes")
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CarWash {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(nullable = false)
    private String status = "ONHOLD"; // ONHOLD, ACTIVE, SUSPENDED

    @Column
    private Integer simultaneousCapacity = 1;

    @Column
    private java.time.LocalTime openingTime;

    @Column
    private java.time.LocalTime closingTime;

    @ElementCollection
    @CollectionTable(name = "car_wash_staff", joinColumns = @JoinColumn(name = "car_wash_id"))
    @MapKeyColumn(name = "day_of_week")
    @Column(name = "staff_count")
    private java.util.Map<String, Integer> staffPerDay = new java.util.HashMap<>();

    @OneToMany(mappedBy = "carWash", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WashType> washTypes = new ArrayList<>();

    @OneToMany(mappedBy = "carWash", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Shift> shifts = new ArrayList<>();

    @OneToMany(mappedBy = "carWash", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    public CarWash(String name, Address address, User admin) {
        this.name = name;
        this.address = address;
        this.admin = admin;
    }
}
