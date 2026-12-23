package sn.estm.service_patient.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_patient.entities.TypeConsultation;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BonRequete {

	@NotNull(message = "Le prix est obligatoire")
	@Positive(message = "Le prix doit être un nombre positif")
	private double prix;
	private String nomPartiP;
	@NotBlank(message="la designation ne doit pa etre vide ")
	private String designation;
	@NotNull(message = "L'identifiant du patient est obligatoire")
	private UUID patientId;
	@NotNull(message = "Le type de consultation est obligatoire")
	private TypeConsultation typeconsultation;
	private LocalDateTime dateCr;
	private LocalDateTime dateM;

}
