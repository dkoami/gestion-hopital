
package sn.estm.service_constante.jpaConverter;

import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_constante.AES.AesEncryptionService;

@Converter
public class EncryptedStringConverter
        implements AttributeConverter<String, String> {

    @Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(String attribute) {

        if (attribute == null || attribute.isBlank()) {
            return attribute;
        }

        return encryptionService.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {

        if (dbData == null || dbData.isBlank()) {
            return dbData;
        }

        return encryptionService.decrypt(dbData);
    }
}
