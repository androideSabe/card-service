package com.haulmer.card_service.infrastructure.security;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.haulmer.card_service.domain.port.out.PanEncryptionPort;

/**
 * Implementación del puerto de cifrado usando AES-256-GCM
 */
@Component
public class AesPanEncryptor implements PanEncryptionPort {

    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private final byte[] encryptionKey;

    /**
     * Recibo la clave en Base64 desde la variable de entorno ENCRYPTION_KEY
     */
    public AesPanEncryptor(@Value("${encryption.key}") String base64Key) {
        this.encryptionKey = Base64.getDecoder().decode(base64Key);
    }

    /**
     * Cifro el PAN usando AES-256-GCM
     *
     * @param pan número de tarjeta en claro
     * @return PAN cifrado en Base64
     */
    @Override
    public String encrypt(String pan) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(encryptionKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] ciphertext = cipher.doFinal(pan.getBytes());

            // Concateno IV + ciphertext para poder descifrar después
            byte[] result = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(ciphertext, 0, result, iv.length, ciphertext.length);

            return Base64.getEncoder().encodeToString(result);

        } catch (Exception e) {
            throw new RuntimeException("Error encrypting PAN", e);
        }
    }

    /**
     * Descifro un PAN previamente cifrado con este mismo encryptor
     *
     * @param encryptedPan PAN cifrado en Base64
     * @return PAN en claro
     */
    @Override
    public String decrypt(String encryptedPan) {
        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedPan);

            byte[] iv = new byte[GCM_IV_LENGTH];
            byte[] ciphertext = new byte[decoded.length - GCM_IV_LENGTH];
            System.arraycopy(decoded, 0, iv, 0, GCM_IV_LENGTH);
            System.arraycopy(decoded, GCM_IV_LENGTH, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,
                    new SecretKeySpec(encryptionKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            return new String(cipher.doFinal(ciphertext));

        } catch (Exception e) {
            throw new RuntimeException("Error decrypting PAN", e);
        }
    }
}
