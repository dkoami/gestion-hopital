
package sn.estm.service_stock.servcies;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import sn.estm.service_stock.Enum.StatusCommande;
import sn.estm.service_stock.dto.CommandeDto;
import sn.estm.service_stock.entities.Categori;
import sn.estm.service_stock.entities.Commande;
import sn.estm.service_stock.entities.Grossiste;
import sn.estm.service_stock.entities.LigneCommande;
import sn.estm.service_stock.entities.Produit;

import sn.estm.service_stock.repositories.CategoriRepository;
import sn.estm.service_stock.repositories.CommandeRepository;
import sn.estm.service_stock.repositories.GrossisteRepository;
import sn.estm.service_stock.repositories.ProduitRepository;

@Service
@RequiredArgsConstructor
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ProduitRepository produitRepository;
    private final GrossisteRepository grossisteRepository;
    private final CategoriRepository categoriRepository;

    @Transactional
    public void creerCommande(CommandeDto request) {

        //  Vérifier la requête
        if (request == null) {
            throw new IllegalArgumentException("La commande est obligatoire.");
        }

        //  Vérifier le grossiste
        if (request.getGrossiste() == null
                || request.getGrossiste().getGid() == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du grossiste est obligatoire.");
        }

        Grossiste grossiste = grossisteRepository.findById(
                request.getGrossiste().getGid()
        ).orElseThrow(() ->
                new RuntimeException("Grossiste introuvable."));

        //  Vérifier les lignes
        if (request.getLignes() == null
                || request.getLignes().isEmpty()) {
            throw new IllegalArgumentException(
                    "La commande doit contenir au moins une ligne.");
        }

        //  Initialiser la commande
        Commande commande = new Commande();
        commande.setDate(LocalDateTime.now());
        commande.setGrossiste(grossiste);
        commande.setStatus(StatusCommande.ENCOUR);

        //  Parcourir les lignes
        for (LigneCommande ligneDto : request.getLignes()) {

            if (ligneDto == null || ligneDto.getProduit() == null) {
                throw new IllegalArgumentException(
                        "Chaque ligne doit spécifier un produit.");
            }

            if (ligneDto.getQte() == null || ligneDto.getQte() <= 0) {
                throw new IllegalArgumentException(
                        "La quantité doit être supérieure à zéro.");
            }

            if (ligneDto.getPrix() == null || ligneDto.getPrix() < 0) {
                throw new IllegalArgumentException(
                        "Le prix doit être positif ou nul.");
            }

            Produit produitDto = ligneDto.getProduit();
            Produit produit;

            // CAS 1 : Produit existant
         //  Vérifier le nom du produit
            if (produitDto.getNomMed() == null
                    || produitDto.getNomMed().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Le nom du produit est obligatoire.");
            }

            //  Vérifier la catégorie
            if (produitDto.getCategori() == null
                    || produitDto.getCategori().getCaid() == null) {

                throw new IllegalArgumentException(
                        "La catégorie du produit est obligatoire.");
            }

            Long caid = produitDto.getCategori().getCaid();

            // 3. Vérifier si le produit existe par son nom et sa catégorie
            produit = produitRepository
                    .findByNomMedIgnoreCaseAndCategori_Caid(
                            produitDto.getNomMed().trim(),
                            caid
                    )
                    .orElse(null);

            //  Si le produit n'existe pas, le créer
            if (produit == null) {

                Categori categorie = categoriRepository.findById(caid)
                        .orElseThrow(() ->
                                new RuntimeException("Catégorie introuvable."));

                Produit nouveauProduit = new Produit();

                nouveauProduit.setNomMed(produitDto.getNomMed().trim());
                nouveauProduit.setPrix(produitDto.getPrix());
                nouveauProduit.setQte(produitDto.getQte());
                nouveauProduit.setPrix(produitDto.getPrix());
                nouveauProduit.setDate(LocalDate.now());
                nouveauProduit.setActive(true);
                nouveauProduit.setCategori(categorie);

                produit = produitRepository.save(nouveauProduit);
            }

            // 6. Créer la ligne de commande
            LigneCommande ligne = new LigneCommande();

            ligne.setProduit(produit);
            ligne.setQte(ligneDto.getQte());
            ligne.setPrix(ligneDto.getPrix());

            // Calcul du sous-total
            double sousTotal = ligneDto.getPrix() * ligneDto.getQte();

            ligne.setSousTotal(sousTotal);

            ligne.setCommande(commande);

            commande.getLignes().add(ligne);
        }

        // 7. Enregistrer la commande avec ses lignes
        commandeRepository.save(commande);
    }
    
    @Transactional
    public List<Commande> validerToutesCommandesEncours() {
        // 1. Récupérer toutes les commandes ayant le statut "Encour"
        List<Commande> commandesEncour = commandeRepository.findByStatus(StatusCommande.ENCOUR);

        // 2. Vérifier s'il y a des commandes à valider
        if (commandesEncour.isEmpty()) {
            throw new IllegalStateException("Aucune commande en cours à valider.");
        }

        List<Commande> commandesValidees = new ArrayList<>();

        // 3. Parcourir, modifier le statut et sauvegarder chaque commande
        for (Commande commande : commandesEncour) {
            commande.setStatus(StatusCommande.VALIDE);
            commandesValidees.add(commandeRepository.save(commande));
        }

        // 4. Retourner la liste des commandes validées
        return commandesValidees;
    }
}
