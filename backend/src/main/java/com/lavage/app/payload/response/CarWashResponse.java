package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CarWashResponse {
    private Long id;
    private String name;
    private String address;
    private Long adminId;
    private List<WashTypeResponse> washTypes;
    private List<ShiftResponse> shifts;
    private Double latitude;
    private Double longitude;
    private String occupancy;
}
