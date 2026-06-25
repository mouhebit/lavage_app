package com.lavage.app.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCarWashRequest {
    private String name;
    private String street;
    private String city;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private Long newAdminId;
}
