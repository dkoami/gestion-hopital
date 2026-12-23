package sn.estm.service_stock.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sn.estm.service_stock.dto.CommandeDto;
import sn.estm.service_stock.entities.Commande;
import sn.estm.service_stock.servcies.CommandeService;


@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
public class CommandeController {

	private final CommandeService commandeService;
    // Passer une nouvelle commande
	
	@PostMapping("/ajout")
    public ResponseEntity<String> creerCommande(@RequestBody CommandeDto request) {
        commandeService.creerCommande(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Commande créée avec succès");
    }
	@PutMapping("/valider")
    public ResponseEntity<List<Commande>> validerToutesCommandes() {
        List<Commande> commandes = commandeService.validerToutesCommandesEncours();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(commandes);
    }
}
