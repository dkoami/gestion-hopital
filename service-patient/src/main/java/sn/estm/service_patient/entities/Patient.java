
package sn.estm.service_patient.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_patient.JpaConverter.EncryptedBoolean;
import sn.estm.service_patient.JpaConverter.EncryptedIntegerConverter;
import sn.estm.service_patient.JpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_patient.JpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID pid;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 255)
    private String pnom;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 255)
    private String prenom;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 255)
    private String profession;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(length = 255)
    private String sexe;

    @Convert(converter = EncryptedIntegerConverter.class)
    @Column(length = 255)
    private Integer age;

    @Convert(converter = EncryptedIntegerConverter.class)
   
    private Integer num;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "adresse_id", nullable = false)
    private Adresse adresse;

    @Column(nullable = false)
    @Convert(converter = EncryptedBoolean.class)
    private boolean actif = true;
    
    @CreationTimestamp
    @Convert(converter = EncryptedLocalDateTimeConverter.class)
    private LocalDateTime dateCr;

    @UpdateTimestamp
    @Convert(converter = EncryptedLocalDateTimeConverter.class)
    private LocalDateTime dateM;
}
