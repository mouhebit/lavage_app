package com.lavage.app.repository;

import com.lavage.app.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.carWash.id = :carWashId AND CAST(o.createdAt AS date) = :date AND o.status = 'COMPLETED'")
    Double sumTotalByCarWashIdAndDate(Long carWashId, @Param("date") java.time.LocalDate date);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.carWash.id = :carWashId AND EXTRACT(YEAR FROM o.createdAt) = :year AND EXTRACT(MONTH FROM o.createdAt) = :month AND o.status = 'COMPLETED'")
    Double sumTotalByCarWashIdAndMonth(Long carWashId, @Param("year") int year, @Param("month") int month);
}
