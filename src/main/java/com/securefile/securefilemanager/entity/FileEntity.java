package com.securefile.securefilemanager.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalName;

    private String storedName;

    private String fileType;

    private long fileSize;

    private String uploadedBy;

    // 🔐 RSA-encrypted AES key (BINARY LARGE OBJECT)
    @Lob
    @Column(nullable = false, columnDefinition = "BLOB")
    private byte[] encryptedAesKey;

    @Column(nullable = false, length = 64)
    private String fileHash;

}
