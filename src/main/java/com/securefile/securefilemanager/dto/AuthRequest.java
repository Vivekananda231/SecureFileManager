package com.securefile.securefilemanager.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}
