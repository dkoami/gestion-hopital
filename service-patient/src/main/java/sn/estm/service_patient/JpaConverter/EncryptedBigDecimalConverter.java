package sn.estm.service_patient.JpaConverter;


import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_patient.AES.AesEncryptionService;

@Converter
public class EncryptedBigDecimalConverter implements AttributeConverter<BigDecimal, String> {

    @Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(BigDecimal attribute) {
        if (attribute == null) {
            return null;
        }
        // toPlainString évite la notation scientifique (1E+3)
        return encryptionService.encrypt(attribute.toPlainString());
    }

    @Override
    public BigDecimal convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return new BigDecimal(encryptionService.decrypt(dbData));
    }
}
