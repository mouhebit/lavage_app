package com.lavage.app.repository;

import com.lavage.app.models.WashSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WashSessionRepository extends JpaRepository<WashSession, Long> {
    List<WashSession> findByCarWashIdAndStatus(Long carWashId, String status);

    @Query("SELECT SUM(w.priceApplied) FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) = :date AND w.status = 'COMPLETED'")
    Double sumPriceByCarWashIdAndDate(Long carWashId, @Param("date") java.time.LocalDate date);

    @Query("SELECT SUM(w.priceApplied) FROM WashSession w WHERE w.carWash.id = :carWashId AND EXTRACT(YEAR FROM w.arrivalTime) = :year AND EXTRACT(MONTH FROM w.arrivalTime) = :month AND w.status = 'COMPLETED'")
    Double sumPriceByCarWashIdAndMonth(Long carWashId, @Param("year") int year, @Param("month") int month);

    @Query("SELECT COUNT(w) FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) = :date AND w.status = :status")
    Long countByCarWashIdAndStatusAndDate(Long carWashId, String status, @Param("date") java.time.LocalDate date);

    @Query("SELECT COUNT(w) FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) = :date AND w.status = 'COMPLETED'")
    Long countCompletedByCarWashIdAndDate(Long carWashId, @Param("date") java.time.LocalDate date);

    // --- Date/hour range queries for AdminDashboard ---
    @Query("SELECT w FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) BETWEEN :from AND :to ORDER BY w.arrivalTime DESC")
    List<WashSession> findByCarWashIdAndDateRange(@Param("carWashId") Long carWashId, @Param("from") java.time.LocalDate from, @Param("to") java.time.LocalDate to);

    @Query("SELECT w FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) = :date AND EXTRACT(HOUR FROM w.arrivalTime) BETWEEN :fromHour AND :toHour ORDER BY w.arrivalTime DESC")
    List<WashSession> findByCarWashIdAndDateAndHourRange(@Param("carWashId") Long carWashId, @Param("date") java.time.LocalDate date, @Param("fromHour") int fromHour, @Param("toHour") int toHour);

    @Query("SELECT w FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) = :date ORDER BY w.arrivalTime DESC")
    List<WashSession> findByCarWashIdAndDate(@Param("carWashId") Long carWashId, @Param("date") java.time.LocalDate date);
    
    @Query("SELECT w FROM WashSession w WHERE w.user.id = :userId AND w.status IN ('WAITING', 'IN_PROGRESS', 'DRYING', 'READY') ORDER BY w.arrivalTime DESC")
    List<WashSession> findActiveSessionsByUser(@Param("userId") Long userId);

    @Query("SELECT w FROM WashSession w WHERE w.carWash.id = :carWashId AND w.status IN ('WAITING', 'IN_PROGRESS', 'DRYING', 'READY') ORDER BY w.arrivalTime ASC")
    List<WashSession> findActiveQueueSessions(@Param("carWashId") Long carWashId);

    @Query("SELECT COUNT(w) FROM WashSession w WHERE w.carWash.id = :carWashId AND w.status IN ('WAITING', 'IN_PROGRESS', 'DRYING')")
    Long countActiveByCarWashId(Long carWashId);

    @Query("SELECT w.washType.name as name, COUNT(w) as value FROM WashSession w WHERE w.carWash.id = :carWashId AND w.status = 'COMPLETED' GROUP BY w.washType.name ORDER BY value DESC")
    List<java.util.Map<String, Object>> getWashTypeQuantityRepartition(Long carWashId);

    @Query("SELECT EXTRACT(HOUR FROM w.arrivalTime) as hour, COUNT(w) as count FROM WashSession w WHERE w.carWash.id = :carWashId AND CAST(w.arrivalTime AS date) = :date GROUP BY EXTRACT(HOUR FROM w.arrivalTime) ORDER BY hour")
    List<java.util.Map<String, Object>> getPeakHours(Long carWashId, @Param("date") java.time.LocalDate date);

    // --- Platform-wide queries for SuperAdmin ---
    @Query("SELECT SUM(w.priceApplied) FROM WashSession w WHERE EXTRACT(YEAR FROM w.arrivalTime) = :year AND EXTRACT(MONTH FROM w.arrivalTime) = :month AND w.status = 'COMPLETED'")
    Double sumAllCarWashesByMonth(@Param("year") int year, @Param("month") int month);

    @Query("SELECT COUNT(w) FROM WashSession w WHERE EXTRACT(YEAR FROM w.arrivalTime) = :year AND EXTRACT(MONTH FROM w.arrivalTime) = :month AND w.status = 'COMPLETED'")
    Long countAllCarWashesByMonth(@Param("year") int year, @Param("month") int month);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("UPDATE WashSession w SET w.washType = null WHERE w.washType.id = :washTypeId")
    void clearWashTypeReferences(@Param("washTypeId") Long washTypeId);
}
