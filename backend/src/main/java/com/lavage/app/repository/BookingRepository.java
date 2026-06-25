package com.lavage.app.repository;

import com.lavage.app.models.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCarWashIdAndBookingDateAndStatusNot(Long carWashId, LocalDate bookingDate, String status);
    List<Booking> findByUserId(Long userId);
    List<Booking> findByCarWashId(Long carWashId);
    long countByUserIdAndStatus(Long userId, String status);

    @Modifying
    @Transactional
    @Query("UPDATE Booking b SET b.washType = null WHERE b.washType.id = :washTypeId")
    void clearWashTypeReferences(@Param("washTypeId") Long washTypeId);
}
