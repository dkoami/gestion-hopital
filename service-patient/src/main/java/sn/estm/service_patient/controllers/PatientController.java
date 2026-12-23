package sn.estm.service_patient.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sn.estm.service_patient.dto.PatientReponse;
import sn.estm.service_patient.dto.PatientRequete;
import sn.estm.service_patient.services.PatientService;

@Slf4j
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

	private final PatientService patientService;
	
	@PostMapping("/ajout")
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
	public ResponseEntity<?> ajoutPatient(@Valid @RequestBody PatientRequete patientRequete){
		PatientReponse reponse= patientService.EnregistrePanient(patientRequete);
		if(reponse==null) {
			return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Un patient avec le nom '" + patientRequete.getPnom() 
                          + "' et le prénom '" + patientRequete.getPrenom() + "' existe déjà !");
		}
		return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reponse);
	}
	@PutMapping("/{pid}")
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
	public ResponseEntity<?> miseAjourPatient(@PathVariable UUID pid,
	                                          @Valid @RequestBody PatientRequete patientRequete) {
	    return patientService.miseAjourPatient(pid, patientRequete)
	            .<ResponseEntity<?>>map(ResponseEntity::ok)
	            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body("Patient non trouvé : " + pid));
	}
	@GetMapping("/{pid}")
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
	public ResponseEntity<?> afficheUnPatient(@PathVariable UUID pid){
		try {
	        PatientReponse patient = patientService.afficherUnPatient(pid);
	        return ResponseEntity.ok(patient);
	    } catch (RuntimeException ex) {
	        return ResponseEntity
	                .status(HttpStatus.NOT_FOUND)
	                .body(ex.getMessage());
	    }
	}
	@GetMapping("/archives/{pid}")
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
	public PatientReponse afficherPatientMemeArchive(@PathVariable UUID pid) {
	    return patientService.afficherPatientMemeArchive(pid);
	}
	@GetMapping("/archives")
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
	public List<PatientReponse> rechercherAvecArchives(@RequestParam(name = "mc", defaultValue = "") String mc) {
	    return patientService.rechercherTousPatients(mc, true);
	}
	@GetMapping
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
	public ResponseEntity<List<PatientReponse>> listePatient(){
		return ResponseEntity.ok(patientService.listePatients());
	}
	
	@GetMapping("/recherche")
	@PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
    public List<PatientReponse> rechercherPatients(@RequestParam(name = "mc", defaultValue = "") String mc) {
        return patientService.rechercherPatients(mc);
    }
	
	@DeleteMapping("/{pid}")
    @PreAuthorize("hasAnyRole('USER-CAISSE','ADMIN')")
    public ResponseEntity<String> supprimerPatient(@PathVariable UUID pid) {
        try {
            patientService.suprimerPatient(pid);
            return ResponseEntity.ok("Patient supprimé avec succès");
        } catch (RuntimeException ex) {
            log.error("Erreur suppression patient {}", pid, ex);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
}
