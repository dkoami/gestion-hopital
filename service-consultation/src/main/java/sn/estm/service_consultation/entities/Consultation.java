package sn.estm.service_consultation.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_consultation.jpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_consultation.jpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Consultation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cid;
    private UUID pid;
    private Long bid;
    @Convert(converter = EncryptedStringConverter.class)
    private String symp;
    @Convert(converter = EncryptedStringConverter.class)
    private String diagn;

//    @OneToOne(mappedBy = "consultation", cascade = CascadeType.ALL)
//    private Sejour sejour;

    @Convert(converter = EncryptedLocalDateTimeConverter.class)
    @CreationTimestamp
    private LocalDateTime dateCr;

    @Convert(converter = EncryptedLocalDateTimeConverter.class)
    @UpdateTimestamp
    private LocalDateTime dateM;

    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Medicament> medicaments = new ArrayList<>();

    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RendezVous> rendezVous = new ArrayList<>();
}