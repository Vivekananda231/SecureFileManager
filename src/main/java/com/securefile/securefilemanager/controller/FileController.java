package com.securefile.securefilemanager.controller;

import com.securefile.securefilemanager.entity.FileEntity;
import com.securefile.securefilemanager.security.HashUtil;
import com.securefile.securefilemanager.service.FileService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    // ===================== UPLOAD =====================
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileEntity> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws Exception {

        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(
                fileService.uploadFile(file, authentication.getName()));
    }

    // ===================== LIST =====================
    @GetMapping
    public ResponseEntity<List<FileEntity>> list(Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(
                fileService.getFilesByUser(authentication.getName()));
    }

    // ===================== DOWNLOAD =====================
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadFile(
            @PathVariable Long id,
            Authentication authentication) throws Exception {

        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        byte[] data = fileService.downloadFile(id, authentication.getName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"file\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    // ===================== PREVIEW =====================
    @GetMapping("/{id}/preview")
    public ResponseEntity<byte[]> previewFile(
            @PathVariable Long id,
            Authentication authentication) throws Exception {

        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        byte[] data = fileService.downloadFile(id, authentication.getName());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    // ===================== HASH =====================
    @GetMapping("/{id}/hash")
    public ResponseEntity<String> getFileHash(
            @PathVariable Long id,
            Authentication authentication) throws Exception {

        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        byte[] data = fileService.downloadFile(id, authentication.getName());
        return ResponseEntity.ok(HashUtil.sha256(data));
    }

    // ===================== DELETE =====================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable Long id,
            Authentication authentication) throws Exception {

        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        fileService.deleteFile(id, authentication.getName());
        return ResponseEntity.ok().build();
    }
}
