package com.lavage.app.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SuperAdminCarWashRequest {
    // Car Wash Info
    @NotBlank
    private String name;
    @NotBlank
    private String street;
    @NotBlank
    private String city;
    @NotBlank
    private String postalCode;
    private Double latitude;
    private Double longitude;

    // Admin Info
    @NotBlank
    private String adminUsername;
    @NotBlank
    @Email
    private String adminEmail;
    @NotBlank
    private String adminFullName;
    private String adminPhone;
    @NotBlank
    private String adminPassword;

    // Subscription Info
    @NotBlank
    private String planName;
    @NotNull
    private Double price;
    private Integer durationMonths;
}
