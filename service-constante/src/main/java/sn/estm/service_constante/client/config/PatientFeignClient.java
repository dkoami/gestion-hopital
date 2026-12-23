package sn.estm.service_constante.client.config;

import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import sn.estm.service_constante.client.BonReponse;
import sn.estm.service_constante.client.PatientReponse;

@FeignClient(name = "service-patient")
public interface PatientFeignClient {
	
	@GetMapping("/api/bons/patient/{pid}")
     List<BonReponse> afficherListeBonPatient(@PathVariable UUID pid);
	//@GetMapping("/api/patients/{id}") 
    //PatientReponse afficheUnPatient(@PathVariable("id") UUID id);
	//@GetMapping("/api/patients/rechercher")
	//List<PatientReponse> rechercherPatients(@RequestParam("motCle") String motCle);
	@GetMapping("/api/patients/archives")
	public List<PatientReponse> rechercherAvecArchives(@RequestParam(name = "mc", defaultValue = "") String mc); 
	
	@GetMapping("/api/patients/archives/{pid}")
	public PatientReponse afficherPatientMemeArchive(@PathVariable UUID pid);    
}

