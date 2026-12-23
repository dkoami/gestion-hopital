package sn.estm.service_patient.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_patient.JpaConverter.EncryptedDoubleConverter;
import sn.estm.service_patient.JpaConverter.EncryptedEnumConverter;
import sn.estm.service_patient.JpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_patient.JpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Bon {
    
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long bid;
	
	@Convert(converter = EncryptedDoubleConverter.class)
	private double prix;
	
	@Convert(converter = EncryptedStringConverter.class)
	private String nomPartiP;
	
	@Convert(converter = EncryptedStringConverter.class)
	private String designation;
	
	@ManyToOne
	@JoinColumn(name="patient_id",nullable = false)
	private Patient patient;
	
	//@Enumerated(EnumType.STRING)         
	@Column(nullable = false)
	@Convert(converter = EncryptedEnumConverter.class)
	private TypeConsultation typeConsultation;
	
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
	private LocalDateTime dateCr;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
	private LocalDateTime dateM;
}
