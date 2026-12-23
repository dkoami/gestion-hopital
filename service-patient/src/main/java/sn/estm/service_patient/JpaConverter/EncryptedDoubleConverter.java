package sn.estm.service_patient.JpaConverter;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.Converter;
import jakarta.persistence.AttributeConverter;
import sn.estm.service_patient.AES.AesEncryptionService;

@Converter
public class EncryptedDoubleConverter implements AttributeConverter<Double, String>{

    @Autowired
    private AesEncryptionService encryptionService;

	@Override
	public String convertToDatabaseColumn(Double attribute) {
		// TODO Auto-generated method stub

        if (attribute == null) {
            return null;
        }

        return encryptionService.encrypt(attribute.toString());
	}

	@Override
	public Double convertToEntityAttribute(String dbData) {
		// TODO Auto-generated method stub
		if (dbData == null || dbData.isBlank()) {
            return null;
        }
		return Double.valueOf(encryptionService.decrypt(dbData));
    
	}
	
    
	

}
