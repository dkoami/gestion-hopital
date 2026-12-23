package sn.estm.service_consultation.jpaConverter;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sn.estm.service_consultation.AES.AesEncryptionService;
import sn.estm.service_consultation.Enums.StatutRendezVous;

@Component
@Converter
public class EncryptedStatutRdvConverter
        implements AttributeConverter<StatutRendezVous, String> {

    @Autowired
    private AesEncryptionService encryptionService;

    @Override
    public String convertToDatabaseColumn(StatutRendezVous attribute) {
        if (attribute == null) {
            return null;
        }
        return encryptionService.encrypt(attribute.name());
    }

    @Override
    public StatutRendezVous convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        String decrypted = encryptionService.decrypt(dbData);
        return StatutRendezVous.valueOf(decrypted);
    }
}
