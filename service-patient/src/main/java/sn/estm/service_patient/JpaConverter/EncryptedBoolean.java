package sn.estm.service_patient.JpaConverter;

import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.AttributeConverter;
import sn.estm.service_patient.AES.AesEncryptionService;

public class EncryptedBoolean implements AttributeConverter<Boolean, String>{
	

    @Autowired
    private AesEncryptionService encryptionService;

	@Override
	public String convertToDatabaseColumn(Boolean attribute) {
		if (attribute == null) {
            return null;
        }
        // toPlainString évite la notation scientifique (1E+3)
        return encryptionService.encrypt(attribute.toString());
	}

	@Override
	public Boolean convertToEntityAttribute(String dbData) {
		// TODO Auto-generated method stub
				if (dbData == null || dbData.isBlank()) {
		            return null;
		        }
				return Boolean.valueOf(encryptionService.decrypt(dbData));
	}

}
