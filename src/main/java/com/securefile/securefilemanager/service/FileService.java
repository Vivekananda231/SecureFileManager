package com.securefile.securefilemanager.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.securefile.securefilemanager.audit.service.AuditService;
import com.securefile.securefilemanager.entity.FileEntity;
import com.securefile.securefilemanager.repository.FileRepository;
import com.securefile.securefilemanager.security.AesEncryptionUtil;
import com.securefile.securefilemanager.security.HashUtil;
import com.securefile.securefilemanager.security.RsaEncryptionUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileService {

    private final AuditService auditService;
    private final FileRepository fileRepository;
    private final RsaEncryptionUtil rsaEncryptionUtil;

    @Value("${file.upload-dir}")
    private String uploadDir;

    // ===================== UPLOAD =====================
    public FileEntity uploadFile(MultipartFile file, String username) throws Exception {

        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String storedName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, storedName);

        // 1️⃣ Hash before encryption
        String fileHash = HashUtil.sha256(file.getBytes());

        // 2️⃣ Generate AES-256 key
        byte[] aesKey = new byte[32];
        new SecureRandom().nextBytes(aesKey);

        // 3️⃣ Encrypt file
        byte[] encryptedFile =
                AesEncryptionUtil.encrypt(file.getBytes(), new String(aesKey));

        // 4️⃣ Encrypt AES key using RSA
        byte[] encryptedAesKey =
                rsaEncryptionUtil.encrypt(aesKey);

        Files.write(filePath, encryptedFile);

        FileEntity entity = new FileEntity();
        entity.setOriginalName(file.getOriginalFilename());
        entity.setStoredName(storedName);
        entity.setFileType(file.getContentType());
        entity.setFileSize(file.getSize());
        entity.setUploadedBy(username);
        entity.setEncryptedAesKey(encryptedAesKey);
        entity.setFileHash(fileHash);

        FileEntity saved = fileRepository.save(entity);

        auditService.log(username, "UPLOAD",
                "Uploaded file: " + file.getOriginalFilename());

        return saved;
    }

    // ===================== META (REQUIRED) =====================
    public FileEntity getFileMeta(Long id, String username) {

        FileEntity entity = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (!entity.getUploadedBy().equals(username)) {
            throw new RuntimeException("Access denied");
        }

        return entity;
    }

    // ===================== DOWNLOAD =====================
    public byte[] downloadFile(Long id, String username) throws Exception {

        FileEntity entity = getFileMeta(id, username);
        Path path = Paths.get(uploadDir, entity.getStoredName());

        byte[] aesKey = rsaEncryptionUtil.decrypt(entity.getEncryptedAesKey());
        byte[] encryptedFile = Files.readAllBytes(path);
        byte[] decryptedFile =
                AesEncryptionUtil.decrypt(encryptedFile, new String(aesKey));

        // Integrity check
        String downloadedHash = HashUtil.sha256(decryptedFile);
        if (!downloadedHash.equals(entity.getFileHash())) {
            auditService.log(username, "INTEGRITY_FAIL",
                    "File tampered: " + entity.getOriginalName());
            throw new RuntimeException("File integrity check failed");
        }

        auditService.log(username, "DOWNLOAD",
                "Downloaded file: " + entity.getOriginalName());

        return decryptedFile;
    }

    // ===================== DELETE =====================
    public void deleteFile(Long id, String username) throws Exception {

        FileEntity entity = getFileMeta(id, username);
        Path path = Paths.get(uploadDir, entity.getStoredName());

        Files.deleteIfExists(path);
        fileRepository.delete(entity);

        auditService.log(username, "DELETE",
                "Deleted file: " + entity.getOriginalName());
    }

    // ===================== LIST =====================
    public List<FileEntity> getFilesByUser(String username) {
        return fileRepository.findByUploadedBy(username);
    }
}
