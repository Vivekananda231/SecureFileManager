package com.securefile.securefilemanager.audit.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String action;   // UPLOAD, DOWNLOAD, DELETE
    
    @Column(length = 500)
    private String description;
    
    @Column(nullable = false)
    private String details;  // filename or fileId
    
    private String ipAddress;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
