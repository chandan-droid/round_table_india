package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.AdminAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {
    List<AdminAuditLog> findByAdminUserId(Long adminId);
    List<AdminAuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    List<AdminAuditLog> findByActionContaining(String action);
}

