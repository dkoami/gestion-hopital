package sn.estm.service_maternite.controllers;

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

import lombok.RequiredArgsConstructor;
import sn.estm.service_maternite.dto.CpnReponse;
import sn.estm.service_maternite.dto.CpnRequest;
import sn.estm.service_maternite.services.CpnService;

@RestController
@RequestMapping("/api/cpn")
@RequiredArgsConstructor
public class CpnController {

	private final CpnService cpnService;
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@PostMapping("/{pid}")
	public ResponseEntity<CpnReponse> creerCpn(@PathVariable UUID pid,
			@RequestBody CpnRequest cpnReq) {
		CpnReponse cpnReponse = cpnService.creerCpn(pid, cpnReq);
		return ResponseEntity.status(HttpStatus.CREATED).body(cpnReponse);
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@GetMapping("/liste")
	public List<CpnReponse> lister() {
	    return cpnService.listerCpn();
	}

	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@GetMapping("/patients/{pid}")
	public List<CpnReponse> listerParPatient(@PathVariable UUID pid) {
	    return cpnService.listerCpnParPatient(pid);
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@PutMapping("/{idCpn}")
	public CpnReponse modifier(@PathVariable Long idCpn, @RequestBody CpnRequest request) {
	    return cpnService.modifierCpn(idCpn, request);
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@GetMapping("/recherche")
	public List<CpnReponse> rechercher(@RequestParam(required = false) String motCle) {
	    return cpnService.rechercherParMotCle(motCle);
	}
	@PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
	@DeleteMapping("/{idCpn}")
	public ResponseEntity<Void> supprimer(@PathVariable Long idCpn) {
	    cpnService.supprimerCpn(idCpn);
	    return ResponseEntity.noContent().build();   // 204
	}
}
