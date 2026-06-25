package com.lavage.app.repository;

import com.lavage.app.models.SuperAdminActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SuperAdminActivityLogRepository extends JpaRepository<SuperAdminActivityLog, Long> {
    List<SuperAdminActivityLog> findTop50ByOrderByPerformedAtDesc();
}
