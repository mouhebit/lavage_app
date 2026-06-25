package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarWashAvailabilityResponse {
    private Long id;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer capacity;
    private Long currentActive;
    private String occupancyStatus; // LOW, MEDIUM, HIGH, FULL
    private Integer waitTimeMinutes;
    private Boolean isOpen;
}
