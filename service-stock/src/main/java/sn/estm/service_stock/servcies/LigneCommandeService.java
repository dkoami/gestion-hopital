package sn.estm.service_stock.servcies;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sn.estm.service_stock.Enum.StatusCommande;
import sn.estm.service_stock.dto.LigneCommandeReponse;
import sn.estm.service_stock.entities.LigneCommande;
import sn.estm.service_stock.entities.Produit;
import sn.estm.service_stock.repositories.LigneCommandeRepository;
import sn.estm.service_stock.repositories.ProduitRepository;

@Service
@RequiredArgsConstructor
public class LigneCommandeService {

	private final LigneCommandeRepository ligneRepo;
	private final ProduitRepository produitRepo;

	// Afficher uniquement les lignes des commandes en cours
    public List<LigneCommandeReponse> afficherLigneCommande() {

        return ligneRepo.findByCommande_Status(StatusCommande.ENCOUR)
                .stream()
                .map(ligne -> {
                    Long produitId = ligne.getProduit().getPrid();
                    Produit produit = produitRepo.findById(produitId)
                            .orElseThrow(() ->
                                new RuntimeException(
                                    "Produit introuvable : " + produitId)
                            );
                    return mapToLigneReponse(ligne, produit);
                })
                .toList();
    }
    public void supprimerLigneCommande(Long ligneId) {

        LigneCommande ligne = ligneRepo.findById(ligneId)
                .orElseThrow(() ->
                    new RuntimeException("Ligne de commande introuvable : " + ligneId));

        // Vérifier que la commande est bien en cours
        if (ligne.getCommande().getStatus() != StatusCommande.ENCOUR) {
            throw new RuntimeException(
                "Impossible de supprimer : la commande n'est plus en cours");
        }

        ligneRepo.delete(ligne);
    }
	public LigneCommandeReponse mapToLigneReponse(LigneCommande ligne, Produit produit) {
	    LigneCommandeReponse reponse = new LigneCommandeReponse();
	    reponse.setPrix(ligne.getPrix());
	    reponse.setQte(ligne.getQte());
	    reponse.setSousTotal(ligne.getSousTotal());
	    reponse.setProduit(produit);
	    return reponse;
	}
	
}
