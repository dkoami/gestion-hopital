package sn.estm.service_maternite.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import sn.estm.service_maternite.dto.ConjointReponse;
import sn.estm.service_maternite.dto.ConjointRequest;
import sn.estm.service_maternite.entities.Conjoint;
import sn.estm.service_maternite.entities.Cpn;
import sn.estm.service_maternite.exception.BonIntrouvableException;
import sn.estm.service_maternite.repositories.ConjointRepository;
import sn.estm.service_maternite.repositories.CpnRepository;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class ConjointService {

    private final CpnRepository cpnRepo;
    private final ConjointRepository conjointRepo;

    public ConjointReponse enregistrerConjoint(Long idCpn, ConjointRequest req) {

        // 1. Récupérer la CPN
        Cpn cpn = cpnRepo.findById(idCpn)
                .orElseThrow(() -> new RuntimeException("CPN introuvable avec id=" + idCpn));
        // 2. Un seul conjoint par CPN
        if (conjointRepo.existsByCpn_IdCpn(idCpn)) {
            throw new BonIntrouvableException("Un conjoint est déjà enregistré pour cette CPN ou Bon deja utilisé");
        }

        // 3. Valider les données
        validerConjoint(req);

        // 4. Créer le conjoint et le lier à la CPN (des deux côtés)
        Conjoint conjoint = new Conjoint();
        requeteToConjoint(conjoint, req);
        conjoint.setCpn(cpn);
        cpn.setConjoint(conjoint);

        // 5. Sauvegarde
        Conjoint saved = conjointRepo.save(conjoint);

        return toConjointReponse(saved);
    }
    public List<ConjointReponse> rechercherParMotCle(String motCle) {

        if (motCle == null || motCle.isBlank()) {
            return listerConjoints();
        }

        String mc = motCle.trim().toLowerCase(Locale.ROOT);

        return conjointRepo.findAllAndCpn()
                .stream()
                .filter(c ->
                        contient(c.getNomEp(), mc)
                        || contient(c.getInstrc(), mc)
                        || contient(c.getProf(), mc)
                        || contient(Objects.toString(c.getEnfV(), null), mc)
                        || contient(Objects.toString(c.getEnfM(), null), mc)
                )
                .map(this::toConjointReponse)
                .toList();
    }

    private boolean contient(String valeur, String mc) {
        return valeur != null && valeur.toLowerCase(Locale.ROOT).contains(mc);
    }
    public List<ConjointReponse> listerConjoints() {
        return conjointRepo.findAll().stream()
                .map(this::toConjointReponse)
                .toList();
    }
    public ConjointReponse afficherConjoint(Long idConj) {
        Conjoint conjoint = conjointRepo.findById(idConj)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun conjoint trouvé avec id=" + idConj));

        return toConjointReponse(conjoint);
    }
    public ConjointReponse afficherConjointParCpn(Long idCpn) {
        Conjoint conjoint = conjointRepo.findByCpn_IdCpn(idCpn)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun conjoint enregistré pour la CPN id=" + idCpn));

        return toConjointReponse(conjoint);
    }
    public ConjointReponse modifierConjoint(Long idConj, ConjointRequest req) {

        // 1. Récupérer le conjoint de cette CPN
        Conjoint conjoint = conjointRepo.findById(idConj)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun conjoint enregistré pour ce cpn"));

        // 2. Valider les données
        validerConjoint(req);

        // 3. Mettre à jour les champs (réutilise la méthode existante)
        requeteToConjoint(conjoint, req);

        // 4. Sauvegarde
        Conjoint saved = conjointRepo.save(conjoint);

        return toConjointReponse(saved);
    }

    private void validerConjoint(ConjointRequest req) {
        if (req.getNomEp() == null || req.getNomEp().isBlank()) {
            throw new RuntimeException("Le nom du conjoint est obligatoire.");
        }
        if ((req.getEnfV() != null && req.getEnfV() < 0)
                || (req.getEnfM() != null && req.getEnfM() < 0)) {
            throw new RuntimeException("Le nombre d'enfants ne peut pas être négatif.");
        }
    }

    private void requeteToConjoint(Conjoint c, ConjointRequest req) {
        c.setNomEp(req.getNomEp());
        c.setEnfV(req.getEnfV());
        c.setEnfM(req.getEnfM());
        c.setInstrc(req.getInstrc());
        c.setProf(req.getProf());
    }

    private ConjointReponse toConjointReponse(Conjoint c) {
        ConjointReponse rep = new ConjointReponse();
        rep.setIdConj(c.getIdConj());
        rep.setIdCpn(c.getCpn().getIdCpn());
        rep.setNomEp(c.getNomEp());
        rep.setEnfV(c.getEnfV());
        rep.setEnfM(c.getEnfM());
        rep.setInstrc(c.getInstrc());
        rep.setProf(c.getProf());
        return rep;
    }
}