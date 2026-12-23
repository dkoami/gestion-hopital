package sn.estm.service_constante.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
import sn.estm.service_constante.dto.ConstanteReponse;
import sn.estm.service_constante.dto.ConstanteRequete;
import sn.estm.service_constante.services.ConstanteService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/constantes")
public class ConstanteController {

	private final ConstanteService constanteService;

	@PostMapping("/{pid}")
	@PreAuthorize("hasAnyRole('USER-CONSTANTE','ADMIN')")
	public ResponseEntity<ConstanteReponse> ajoutConstante(@PathVariable UUID pid,
			@Valid @RequestBody ConstanteRequete contanteRequete) {
		ConstanteReponse constante = constanteService.CreerConstante(pid,contanteRequete);
	    if(constante==null) {
	    	ResponseEntity.noContent().build();
	    }
		return ResponseEntity.status(HttpStatus.CREATED).body(constante);
	}

	@GetMapping("/liste")
	@PreAuthorize("hasAnyRole('USER-CONSTANTE','ADMIN')")
	public ResponseEntity<?> listerToutesLesConstante() {
		List<ConstanteReponse> constante = constanteService.listeDesConstantePatient();
		if (constante.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(constante);
	}
	@GetMapping()
	@PreAuthorize("hasAnyRole('USER-CONSTANTE','ADMIN')")
	public List<ConstanteReponse> listeDesConstantes(
			@RequestParam(required = false, defaultValue = "")
			String motCle) {
	    return constanteService.listeDesConstantePatient(motCle);
	}
	@GetMapping("/{constid}")
	@PreAuthorize("hasAnyRole('USER-CONSTANTE','ADMIN')")
	public ResponseEntity<ConstanteReponse> obtenirUneConstante(@PathVariable Long constid) {
		return ResponseEntity.ok(constanteService.obtenirUneConstante(constid));
	}
	@PutMapping("/{constid}")
	@PreAuthorize("hasAnyRole('USER-CONSTANTE','ADMIN')")
	public ResponseEntity<ConstanteReponse> modifierConstante(@PathVariable Long constid,
			@RequestBody ConstanteRequete constanteReq) {
		return constanteService.miseAjourConstante(constid, constanteReq)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
	@DeleteMapping("/{constid}")
	@PreAuthorize("hasAnyRole('USER-CONSTANTE','ADMIN')")
	public ResponseEntity<?> supprimerConsultation(@PathVariable Long constid) {
		constanteService.suprimerConstante(constid);
		return ResponseEntity.ok("constante supprimé avec succès");
	}
}
