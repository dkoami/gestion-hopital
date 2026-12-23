package sn.estm.service_consultation.controllers;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sn.estm.service_consultation.dto.PatientHospitaliseDTO;
import sn.estm.service_consultation.dto.SejourReponse;
import sn.estm.service_consultation.dto.SejourRequete;
import sn.estm.service_consultation.services.SejourService;

@RestController
@RequestMapping("/api/sejours")
@RequiredArgsConstructor
public class SejourController {

	private final SejourService sejourService;
	
	@PostMapping()
	public ResponseEntity<SejourReponse> ajoutSejour( @RequestBody SejourRequete sejourRequete) {
		
	    SejourReponse sejour = sejourService.creerSejour(sejourRequete);
		return ResponseEntity.status(HttpStatus.CREATED).body(sejour);
	}
	@GetMapping("/liste")
	public ResponseEntity<?> listerToutesLesSejour() {
		List<SejourReponse> sejour = sejourService.listeSejour();
		if (sejour.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(sejour);
	}
	@PatchMapping("/{sid}/terminer")
    public ResponseEntity<SejourReponse> terminerSejour(@PathVariable Long sid) {
		
        return ResponseEntity.ok(sejourService.terminerSejour(sid));
    }

    @PatchMapping("/{sid}/annuler")
    public ResponseEntity<SejourReponse> annulerSejour(@PathVariable Long sid) {
        return ResponseEntity.ok(sejourService.annulerSejour(sid));
    }
    @GetMapping("/{sid}")
    public ResponseEntity<PatientHospitaliseDTO>afficherDetailsPatientHospitalise(@PathVariable Long sid) {
        PatientHospitaliseDTO details = sejourService.afficherDetailsPatientHospitalise(sid);
        return ResponseEntity.ok(details);
    }
    @GetMapping("/ordonance/{sid}")
    public ResponseEntity<byte[]> imprimerOrdonnance(@PathVariable Long sid) throws Exception {

        // Récupérer les informations du patient hospitalisé
        PatientHospitaliseDTO dto = sejourService.afficherDetailsPatientHospitalise(sid);
        
        // Générer le document PDF
        byte[] pdf = sejourService.genererOrdonnance(dto);
        
        // Retourner le PDF au navigateur
        return ResponseEntity.ok()
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"ordonnance.pdf\""
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
	@DeleteMapping("/{sid}")
	public ResponseEntity<?> supprimerPatient(@PathVariable Long sid) {
		sejourService.suprimerSejour(sid);
	    return ResponseEntity.ok("Medicament prescrit supprimé avec succès");
	}
}
