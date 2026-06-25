package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SuperAdminCarWashResponse {
    private Long id;
    private String name;
    private String street;
    private String city;
    private String postalCode;
    private String adminUsername;
    private String adminEmail;
    private String subscriptionStatus;
    private LocalDate subscriptionEndDate;
    private String planName;
    private Double subscriptionPrice;   // NEW
    private LocalDate subscriptionStartDate; // NEW
}
