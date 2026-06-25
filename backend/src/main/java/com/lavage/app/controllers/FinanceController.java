package com.lavage.app.controllers;

import com.lavage.app.models.Expense;
import com.lavage.app.models.ExpenseCategory;
import com.lavage.app.models.DailyCashReport;
import com.lavage.app.payload.response.FinanceReportResponse;
import com.lavage.app.services.FinanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    @Autowired
    FinanceService financeService;

    @PostMapping("/expenses")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<Expense> addExpense(@RequestBody Map<String, String> request) {
        Long carWashId = Long.parseLong(request.get("carWashId"));
        ExpenseCategory category = ExpenseCategory.valueOf(request.get("category"));
        Double amount = Double.parseDouble(request.get("amount"));
        String description = request.get("description");
        LocalDate date = LocalDate.parse(request.get("date"));
        
        return ResponseEntity.ok(financeService.addExpense(carWashId, category, amount, description, date));
    }

    @GetMapping("/daily-revenue/{carWashId}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<FinanceReportResponse> getDailyRevenue(@PathVariable Long carWashId, @RequestParam String date) {
        LocalDate reportDate = LocalDate.parse(date);
        return ResponseEntity.ok(financeService.getDailyReport(carWashId, reportDate));
    }

    @GetMapping("/monthly-revenue/{carWashId}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<FinanceReportResponse> getMonthlyRevenue(@PathVariable Long carWashId, @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(financeService.getMonthlyReport(carWashId, year, month));
    }

    @GetMapping("/report/{carWashId}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<DailyCashReport> getDailyReport(@PathVariable Long carWashId, @RequestParam String date) {
        LocalDate reportDate = LocalDate.parse(date);
        return ResponseEntity.ok(financeService.generateDailyReport(carWashId, reportDate));
    }
}
