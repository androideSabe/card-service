package com.haulmer.card_service.domain.port.out;

public interface PanEncryptionPort {

    String encrypt(String pan);

    String decrypt(String encryptedPan);
}
