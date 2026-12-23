
package sn.estm.service_consultation.jpaConverter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_consultation.AES.AesEncryptionService;

@Component
@Converter
public class EncryptedIntegerConverter
        implements AttributeConverter<Integer, String> {

    @Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(Integer attribute) {

        if (attribute == null) {
            return null;
        }

        return encryptionService.encrypt(attribute.toString());
    }

    @Override
    public Integer convertToEntityAttribute(String dbData) {

        if (dbData == null || dbData.isBlank()) {
            return null;
        }

        String decrypted = encryptionService.decrypt(dbData);

        return Integer.valueOf(decrypted);
    }
}
