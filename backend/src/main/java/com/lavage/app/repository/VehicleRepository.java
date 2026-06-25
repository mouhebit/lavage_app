package com.lavage.app.repository;

import com.lavage.app.models.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByUserId(Long userId);
    
    Optional<Vehicle> findByIdAndUserId(Long id, Long userId);
    
    boolean existsByLicensePlateAndUserId(String licensePlate, Long userId);
    
    Optional<Vehicle> findByUserIdAndIsDefaultTrue(Long userId);
    
    long countByUserId(Long userId);
}
