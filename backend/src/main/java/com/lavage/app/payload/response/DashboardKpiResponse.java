package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DashboardKpiResponse {
    private Double revenueToday;
    private Long vehiclesProcessed;
    private Long inProgress;
    private Double occupancyRate;
}
