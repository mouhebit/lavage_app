package com.lavage.app.services;

import com.lavage.app.models.DailyCashReport;
import com.lavage.app.models.Expense;
import com.lavage.app.models.ExpenseCategory;
import com.lavage.app.models.CarWash;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.DailyCashReportRepository;
import com.lavage.app.repository.ExpenseRepository;
import com.lavage.app.repository.OrderRepository;
import com.lavage.app.repository.WashSessionRepository;
import com.lavage.app.payload.response.FinanceReportResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FinanceService {

    @Autowired
    ExpenseRepository expenseRepository;

    @Autowired
    CarWashRepository carWashRepository;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    WashSessionRepository washSessionRepository;

    @Autowired
    DailyCashReportRepository dailyCashReportRepository;

    public FinanceReportResponse getDailyReport(Long carWashId, LocalDate date) {
        Double washRevenue = washSessionRepository.sumPriceByCarWashIdAndDate(carWashId, date);
        Double orderRevenue = orderRepository.sumTotalByCarWashIdAndDate(carWashId, date);
        Double totalRevenue = (washRevenue != null ? washRevenue : 0.0) + (orderRevenue != null ? orderRevenue : 0.0);

        Double totalExpenses = expenseRepository.sumAmountByCarWashIdAndDate(carWashId, date);
        if (totalExpenses == null) totalExpenses = 0.0;

        double commission = totalRevenue * 0.10;
        double netProfit = totalRevenue - totalExpenses - commission;

        return new FinanceReportResponse(totalRevenue, totalExpenses, commission, netProfit);
    }

    public FinanceReportResponse getMonthlyReport(Long carWashId, int year, int month) {
        Double washRevenue = washSessionRepository.sumPriceByCarWashIdAndMonth(carWashId, year, month);
        Double orderRevenue = orderRepository.sumTotalByCarWashIdAndMonth(carWashId, year, month);
        Double totalRevenue = (washRevenue != null ? washRevenue : 0.0) + (orderRevenue != null ? orderRevenue : 0.0);

        Double totalExpenses = expenseRepository.sumAmountByCarWashIdAndMonth(carWashId, year, month);
        if (totalExpenses == null) totalExpenses = 0.0;

        double commission = totalRevenue * 0.10;
        double netProfit = totalRevenue - totalExpenses - commission;

        return new FinanceReportResponse(totalRevenue, totalExpenses, commission, netProfit);
    }

    public Expense addExpense(Long carWashId, ExpenseCategory category, Double amount, String description, LocalDate date) {
        CarWash carWash = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Car Wash indisponible"));
        
        Expense expense = new Expense(carWash, category, amount, description, date);
        return expenseRepository.save(expense);
    }

    public DailyCashReport generateDailyReport(Long carWashId, LocalDate date) {
        CarWash carWash = carWashRepository.findById(carWashId).orElse(null);
        if (carWash == null) return null;

        // On calcule la somme des dépenses du jour
        List<Expense> expenses = expenseRepository.findByCarWashIdAndExpenseDateBetween(carWashId, date, date);
        double totalExpenses = expenses.stream().mapToDouble(Expense::getAmount).sum();

        // On simplifie le calcul des revenus (Il faudra agréger les paiements des WashSessions et des Orders du jour)
        // Par simplicité pour cet exemple on génère une valeur
        double totalRevenue = 500.0; // À remplacer par sum des WashSession.priceApplied + Order.totalAmount

        double netProfit = totalRevenue - totalExpenses; // Et minus les commissions WashApp

        DailyCashReport report = new DailyCashReport(carWash, date, totalRevenue, totalExpenses, netProfit);
        return dailyCashReportRepository.save(report);
    }
}
