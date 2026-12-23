package sn.estm.service_maternite.jpaConverter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_maternite.AES.AesEncryptionService;
import sn.estm.service_maternite.entities.StatutAccouchement;


@Converter
@Component
public class EncryptedEnumConverter  implements AttributeConverter<StatutAccouchement, String>{

	@Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(StatutAccouchement attribute) {
        if (attribute == null) {
            return null;
        }
        return encryptionService.encrypt(attribute.name());
    }

    @Override
    public StatutAccouchement convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        String decrypted = encryptionService.decrypt(dbData);
        return StatutAccouchement.valueOf(decrypted);
    }
}
