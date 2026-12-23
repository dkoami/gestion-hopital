package sn.estm.service_stock.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sn.estm.service_stock.dto.LigneCommandeReponse;
import sn.estm.service_stock.servcies.LigneCommandeService;

@RestController
@RequestMapping("/api/lignes")
@RequiredArgsConstructor
public class LigneCommandeControllers {

	private final LigneCommandeService ligneCommandeService;

	 @GetMapping("/liste")
	    public ResponseEntity<List<LigneCommandeReponse>> afficherLigneCommande() {
	        List<LigneCommandeReponse> lignes =
	                ligneCommandeService.afficherLigneCommande();
	        return ResponseEntity.ok(lignes);
	    }
	 @DeleteMapping("/supprimer/{lcid}")
		public ResponseEntity<?> supprimerLigne(@PathVariable Long lcid) {
			ligneCommandeService.supprimerLigneCommande(lcid);
			return ResponseEntity.ok("Ligne de commande supprimée avec succès");
		}
}
