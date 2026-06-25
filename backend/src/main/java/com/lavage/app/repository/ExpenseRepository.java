package com.lavage.app.repository;

import com.lavage.app.models.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByCarWashIdAndExpenseDateBetween(Long carWashId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.carWash.id = :carWashId AND e.expenseDate = :date")
    Double sumAmountByCarWashIdAndDate(Long carWashId, @Param("date") LocalDate date);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.carWash.id = :carWashId AND EXTRACT(YEAR FROM e.expenseDate) = :year AND EXTRACT(MONTH FROM e.expenseDate) = :month")
    Double sumAmountByCarWashIdAndMonth(Long carWashId, @Param("year") int year, @Param("month") int month);
}
