package sn.estm.service_patient.entities;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_patient.JpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Adresse {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long aid;
@Convert(converter = EncryptedStringConverter.class)
private String ville;
@Convert(converter = EncryptedStringConverter.class)
private String quart;
}
