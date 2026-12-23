package sn.estm.service_maternite.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sn.estm.service_maternite.dto.AccouchementReponse;
import sn.estm.service_maternite.dto.AccouchementRequest;
import sn.estm.service_maternite.services.AccouchementService;

@RestController
@RequestMapping("/api/cpn")
@RequiredArgsConstructor
public class AccouchementController {

	private final AccouchementService accouchementService;
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@PostMapping("/accouchement")
	    public ResponseEntity<AccouchementReponse> enregistrer(
	            @RequestBody AccouchementRequest request) {
	        AccouchementReponse rep = accouchementService.enregistrerAccouchement( request);
	        return ResponseEntity.status(HttpStatus.CREATED).body(rep);
	    }
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@PutMapping("/accouchements/{idAccouch}")
	public AccouchementReponse modifier(
	        @PathVariable Long idAccouch,
	        @RequestBody AccouchementRequest request) {
	    return accouchementService.modifierAccouchement(idAccouch, request);
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@GetMapping("/accouchements")
	public List<AccouchementReponse> lister() {
	    return accouchementService.listerAccouchements();
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@GetMapping("/accouchements/recherche")
	public List<AccouchementReponse> rechercher(@RequestParam(required = false) String motCle) {
		return accouchementService.rechercherParMotCle(motCle);
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@GetMapping("/{idAccouch}")
	public AccouchementReponse detail(@PathVariable Long idAccouch) {
		return accouchementService.detailAccouchement(idAccouch);
	}
}
