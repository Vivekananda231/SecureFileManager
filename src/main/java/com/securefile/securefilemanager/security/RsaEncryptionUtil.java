package com.securefile.securefilemanager.security;

import java.io.InputStream;
import java.security.Key;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;

import javax.crypto.Cipher;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class RsaEncryptionUtil {

    @Value("${rsa.keystore}")
    private String keystore;

    @Value("${rsa.store-password}")
    private String storePassword;

    @Value("${rsa.key-alias}")
    private String keyAlias;

    @Value("${rsa.key-password}")
    private String keyPassword;

    private KeyStore loadKeyStore() throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        InputStream is = new ClassPathResource(keystore).getInputStream();
        ks.load(is, storePassword.toCharArray());
        return ks;
    }

    public PublicKey getPublicKey() throws Exception {
        KeyStore ks = loadKeyStore();
        return ks.getCertificate(keyAlias).getPublicKey();
    }

    public PrivateKey getPrivateKey() throws Exception {
        KeyStore ks = loadKeyStore();
        Key key = ks.getKey(keyAlias, keyPassword.toCharArray());
        return (PrivateKey) key;
    }

    public byte[] encrypt(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, getPublicKey());
        return cipher.doFinal(data);
    }

    public byte[] decrypt(byte[] encrypted) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, getPrivateKey());
        return cipher.doFinal(encrypted);
    }
}
