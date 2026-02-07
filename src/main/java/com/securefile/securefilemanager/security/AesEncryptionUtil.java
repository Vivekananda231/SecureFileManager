package com.securefile.securefilemanager.security;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;

public class AesEncryptionUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;   // 96 bits (recommended for GCM)
    private static final int TAG_LENGTH = 128; // Authentication tag length

    //  Encrypt
    public static byte[] encrypt(byte[] data, String secretKey) throws Exception {

        byte[] iv = new byte[IV_LENGTH];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);

        SecretKeySpec keySpec =
                new SecretKeySpec(secretKey.getBytes(), ALGORITHM);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);

        byte[] encryptedData = cipher.doFinal(data);

        // Combine IV + encrypted data
        byte[] encryptedWithIv = new byte[IV_LENGTH + encryptedData.length];
        System.arraycopy(iv, 0, encryptedWithIv, 0, IV_LENGTH);
        System.arraycopy(encryptedData, 0, encryptedWithIv, IV_LENGTH, encryptedData.length);

        return encryptedWithIv;
    }

    //  Decrypt
    public static byte[] decrypt(byte[] encryptedData, String secretKey) throws Exception {

        byte[] iv = Arrays.copyOfRange(encryptedData, 0, IV_LENGTH);
        byte[] cipherText = Arrays.copyOfRange(encryptedData, IV_LENGTH, encryptedData.length);

        SecretKeySpec keySpec =
                new SecretKeySpec(secretKey.getBytes(), ALGORITHM);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);

        return cipher.doFinal(cipherText);
    }
}

