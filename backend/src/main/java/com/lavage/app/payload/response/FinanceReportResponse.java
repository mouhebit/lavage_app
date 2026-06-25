package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FinanceReportResponse {
    private Double totalRevenue;
    private Double totalExpenses;
    private Double commission;
    private Double netProfit;
}
