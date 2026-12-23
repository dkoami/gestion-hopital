package sn.estm.service_consultation.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_consultation.Enums.StatutSejour;
import sn.estm.service_consultation.entities.Medicament;
import sn.estm.service_consultation.entities.RendezVous;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PatientHospitaliseDTO {

	// Patient
	private Integer num;
    private String nom;
    private String prenom;
    
    // sejour
    private LocalDate dateCrSej;
    private LocalDate dateSortie;
    private StatutSejour statut;
    
    // Consultation
    private Long cid;
    private String symp;
    private String diagn;
    private LocalDateTime dateCr;
    private List<MedicamentReponse> medicaments = new ArrayList<>();
    private List<RendezVousReponse> rendezVous = new ArrayList<>();
}
