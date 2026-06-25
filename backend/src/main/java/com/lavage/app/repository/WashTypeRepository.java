package com.lavage.app.repository;

import com.lavage.app.models.WashType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WashTypeRepository extends JpaRepository<WashType, Long> {
    List<WashType> findByCarWashId(Long carWashId);
}
