package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WashTypeResponse {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer estimatedDuration;
    private Long carWashId;
}
