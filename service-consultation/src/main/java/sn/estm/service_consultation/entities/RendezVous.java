package sn.estm.service_consultation.entities;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
import sn.estm.service_consultation.Enums.StatutRendezVous;
import sn.estm.service_consultation.jpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_consultation.jpaConverter.EncryptedStatutRdvConverter;
import sn.estm.service_consultation.jpaConverter.EncryptedStringConverter;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RendezVous {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rid;
	@Convert(converter = EncryptedStringConverter.class)
    private String texte;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
    private LocalDateTime debut;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
    private LocalDateTime fin;
    private String couleur;
    
   // @Enumerated(EnumType.STRING)
    @Convert(converter = EncryptedStatutRdvConverter.class)
    private StatutRendezVous status;
    @JoinColumn(name = "consultation_id", nullable = false)
    @ManyToOne
    @JsonIgnore
    private Consultation consultation;
}
