package sn.estm.service_constante.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_constante.jpaConverter.EncryptedIntegerConverter;
import sn.estm.service_constante.jpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_constante.jpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Constante {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long constid;
	private Long bid;
	private UUID pid;
	@Convert(converter = EncryptedIntegerConverter.class)
	private Integer poids;
	@Convert(converter = EncryptedIntegerConverter.class)
	private Integer taille;
	@Convert(converter = EncryptedIntegerConverter.class)
	private Integer tension;
	@Convert(converter = EncryptedIntegerConverter.class)
	private Integer temp;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
	private LocalDateTime dateCr;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
	private LocalDateTime dateM; 
}
