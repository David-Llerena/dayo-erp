package com.dayo.erp.sri.firma;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cifrado AES-256-GCM para almacenar el .p12 y el password.
 * La clave se deriva del JWT_SECRET (suficiente para Fase 2; en produccion
 * se recomienda una clave dedicada en variable de entorno KMS).
 */
@Slf4j
@Service
public class CryptoService {

    private static final String ALGO = "AES";
    private static final String TRANSFORM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;
    private static final int IV_BYTES = 12;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    public CryptoService(@Value("${app.jwt.secret}") String secret) {
        try {
            // Deriva una clave AES-256 a partir del secret usando SHA-256.
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] keyBytes = sha.digest(secret.getBytes(StandardCharsets.UTF_8));
            this.key = new SecretKeySpec(keyBytes, ALGO);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo inicializar CryptoService", e);
        }
    }

    public byte[] encryptBytes(byte[] data) {
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] cipherText = cipher.doFinal(data);
            byte[] result = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(cipherText, 0, result, iv.length, cipherText.length);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Error al cifrar", e);
        }
    }

    public byte[] decryptBytes(byte[] encrypted) {
        try {
            byte[] iv = new byte[IV_BYTES];
            System.arraycopy(encrypted, 0, iv, 0, IV_BYTES);
            byte[] cipherText = new byte[encrypted.length - IV_BYTES];
            System.arraycopy(encrypted, IV_BYTES, cipherText, 0, cipherText.length);
            Cipher cipher = Cipher.getInstance(TRANSFORM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            return cipher.doFinal(cipherText);
        } catch (Exception e) {
            throw new RuntimeException("Error al descifrar", e);
        }
    }

    public String encryptString(String plain) {
        return Base64.getEncoder().encodeToString(encryptBytes(plain.getBytes(StandardCharsets.UTF_8)));
    }

    public String decryptString(String encryptedB64) {
        return new String(decryptBytes(Base64.getDecoder().decode(encryptedB64)), StandardCharsets.UTF_8);
    }
}
