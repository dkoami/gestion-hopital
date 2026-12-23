package sn.estm.service_consultation.jpaConverter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_consultation.AES.AesEncryptionService;
import sn.estm.service_consultation.Enums.StatutSejour;

@Component
@Converter
public class EncryptedStatutSjrConverter implements AttributeConverter<StatutSejour, String>{

	@Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(StatutSejour attribute) {
        if (attribute == null) {
            return null;
        }
        return encryptionService.encrypt(attribute.name());
    }

    @Override
    public StatutSejour convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        String decrypted = encryptionService.decrypt(dbData);
        return StatutSejour.valueOf(decrypted);
    }
}
