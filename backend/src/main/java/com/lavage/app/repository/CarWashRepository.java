package com.lavage.app.repository;

import com.lavage.app.models.CarWash;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarWashRepository extends JpaRepository<CarWash, Long> {
    List<CarWash> findByAdminId(Long adminId);
    Boolean existsByName(String name);
}
