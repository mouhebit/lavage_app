package com.lavage.app.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSubscriptionRequest {
    private String planName;
    private Double price;
    private Integer durationMonths; // additional months to add
    private String status; // ACTIVE, SUSPENDED, EXPIRED
}
