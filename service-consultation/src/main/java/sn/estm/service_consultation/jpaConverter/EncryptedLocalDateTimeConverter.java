package sn.estm.service_consultation.jpaConverter;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_consultation.AES.AesEncryptionService;

@Component
@Converter
public class EncryptedLocalDateTimeConverter implements AttributeConverter<LocalDateTime, String> {

    @Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(LocalDateTime attribute) {
        if (attribute == null) {
            return null;
        }
        // Format ISO-8601 : 2026-12-03T14:30:00
        return encryptionService.encrypt(attribute.toString());
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(encryptionService.decrypt(dbData));
    }
}
