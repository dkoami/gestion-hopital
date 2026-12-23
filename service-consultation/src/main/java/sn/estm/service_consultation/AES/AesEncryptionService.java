
package sn.estm.service_consultation.AES;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.stereotype.Service;

@Service
public class AesEncryptionService {

    private static final String PREFIX = "ENC:v1:";

    private final AesGcmBytesEncryptor encryptor;

    public AesEncryptionService(
            @Value("${app.crypto.password}") String password,
            @Value("${app.crypto.salt}") String salt) {

        this.encryptor = AesGcmBytesEncryptor
                .withPassword(password, salt)
                .build();
    }

    // Chiffrer
    public String encrypt(String data) {

        if (data == null || data.isBlank()) {
            return data;
        }

        // Éviter de chiffrer deux fois une donnée
        if (data.startsWith(PREFIX)) {
            return data;
        }

        byte[] encrypted = encryptor.encrypt(
                data.getBytes(StandardCharsets.UTF_8)
        );

        return PREFIX + Base64.getEncoder().encodeToString(encrypted);
    }

    // Déchiffrer
    public String decrypt(String data) {

        if (data == null || data.isBlank()) {
            return data;
        }

        // Anciennes données : elles sont déjà en clair
        if (!data.startsWith(PREFIX)) {
            return data;
        }

        // Retirer le préfixe
        String encryptedData = data.substring(PREFIX.length());

        byte[] encrypted = Base64.getDecoder()
                .decode(encryptedData);

        byte[] decrypted = encryptor.decrypt(encrypted);

        return new String(decrypted, StandardCharsets.UTF_8);
    }
}
