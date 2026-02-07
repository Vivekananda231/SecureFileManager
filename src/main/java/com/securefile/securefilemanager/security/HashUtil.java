package com.securefile.securefilemanager.security;

import java.security.MessageDigest;

public class HashUtil {

    public static String sha256(byte[] data) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(data);

        StringBuilder hex = new StringBuilder();
        for (byte b : hashBytes) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }
}
