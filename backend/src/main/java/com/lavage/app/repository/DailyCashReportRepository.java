package com.lavage.app.repository;

import com.lavage.app.models.DailyCashReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyCashReportRepository extends JpaRepository<DailyCashReport, Long> {
    List<DailyCashReport> findByCarWashIdAndReportDateBetween(Long carWashId, LocalDate startDate, LocalDate endDate);
}
