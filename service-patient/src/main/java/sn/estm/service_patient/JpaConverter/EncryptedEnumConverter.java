package sn.estm.service_patient.JpaConverter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_patient.AES.AesEncryptionService;
import sn.estm.service_patient.entities.TypeConsultation;


@Converter
@Component
public class EncryptedEnumConverter  implements AttributeConverter<TypeConsultation, String>{

	@Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(TypeConsultation attribute) {
        if (attribute == null) {
            return null;
        }
        return encryptionService.encrypt(attribute.name());
    }

    @Override
    public TypeConsultation convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        String decrypted = encryptionService.decrypt(dbData);
        return TypeConsultation.valueOf(decrypted);
    }
}
