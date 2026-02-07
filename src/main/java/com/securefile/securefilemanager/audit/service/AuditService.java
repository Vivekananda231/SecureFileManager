package com.securefile.securefilemanager.audit.service;

import com.securefile.securefilemanager.audit.entity.AuditLog;
import com.securefile.securefilemanager.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    // ===================== LOG EVENT =====================
    public void log(String username, String action, String details) {

        AuditLog log = new AuditLog();
        log.setUsername(username);
        log.setAction(action);
        log.setDetails(details);
        log.setTimestamp(LocalDateTime.now());

        auditLogRepository.save(log);
    }

    // ===================== PAGINATION + FILTER =====================
    public Page<AuditLog> getAuditLogs(
            String username,
            String action,
            int page,
            int size
    ) {

        PageRequest pageable = PageRequest.of(page, size);

        if (username != null && action != null) {
            return auditLogRepository
                    .findByUsernameAndAction(username, action, pageable);
        }

        if (username != null) {
            return auditLogRepository
                    .findByUsername(username, pageable);
        }

        if (action != null) {
            return auditLogRepository
                    .findByAction(action, pageable);
        }

        return auditLogRepository.findAll(pageable);
    }
}
