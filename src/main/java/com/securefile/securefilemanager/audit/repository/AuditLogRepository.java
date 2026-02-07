package com.securefile.securefilemanager.audit.repository;

import com.securefile.securefilemanager.audit.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Filter by username
    Page<AuditLog> findByUsername(String username, Pageable pageable);

    // Filter by action
    Page<AuditLog> findByAction(String action, Pageable pageable);

    // Filter by username + action
    Page<AuditLog> findByUsernameAndAction(String username, String action, Pageable pageable);
}
