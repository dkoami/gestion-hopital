package sn.estm.service_consultation.client.config;

import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import sn.estm.service_consultation.clients.BonReponse;
import sn.estm.service_consultation.clients.PatientReponse;

@FeignClient(name = "service-patient")
public interface PatientFeignClient {
	
	@GetMapping("/api/bons/patient/{pid}")
     List<BonReponse> afficherListeBonPatient(@PathVariable UUID pid);
	//@GetMapping("/api/patients/{id}") 
    //PatientReponse afficheUnPatient(@PathVariable("id") UUID id);
    //@GetMapping("/api/patients/recherche")
    //public List<PatientReponse> rechercherPatients(@RequestParam(name = "mc", defaultValue = "") String mc);

    @GetMapping("/api/patients/archives")
	public List<PatientReponse> rechercherAvecArchives(@RequestParam(name = "mc", defaultValue = "") String mc); 
	
	@GetMapping("/api/patients/archives/{pid}")
	public PatientReponse afficherPatientMemeArchive(@PathVariable UUID pid);
}
