package sn.estm.service_maternite.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import sn.estm.service_maternite.clients.BonReponse;
import sn.estm.service_maternite.clients.PatientReponse;
import sn.estm.service_maternite.clients.config.PatientFeignClient;
import sn.estm.service_maternite.dto.CpnReponse;
import sn.estm.service_maternite.dto.CpnRequest;
import sn.estm.service_maternite.entities.Cpn;
import sn.estm.service_maternite.exception.BonIntrouvableException;
import sn.estm.service_maternite.repositories.CpnRepository;


@Service
@RequiredArgsConstructor
@Transactional
public class CpnService {
	private final PatientFeignClient patientFeignClient;
	private final CpnRepository cpnRepo;
	public CpnReponse creerCpn(UUID pid, CpnRequest cpnReq) {
		
		// Récupération des bons du patient via Feign Client
	List<BonReponse> bonReponse = patientFeignClient.afficherListeBonPatient(pid);


		if (bonReponse == null || bonReponse.isEmpty()) {
			throw new BonIntrouvableException("Aucun bon trouvé pour ce patient.");
		}
		Long bonIdLibre = null;
		// verifier si le dernier bon de consultation acheté est utilise pour la
		// consultation
		for (BonReponse bon : bonReponse) {
			boolean existBonConsult = cpnRepo.existsByBid(bon.getBid());
			if (!existBonConsult) {
				bonIdLibre = bon.getBid();
			}
		}

		if (bonIdLibre == null) {
			throw new BonIntrouvableException("Aucun bon trouvé pour ce patient.");
		}
		// Création et sauvegarde de cpn
		Cpn cpn = new Cpn();
		cpn.setBid(bonIdLibre);
		cpn.setPid(pid);
		requeteToCpn(cpn,cpnReq);
		Cpn saveCpn = cpnRepo.save(cpn);
		CpnReponse.PatientDetails patientDetails = chargerPatientDetails(pid);
		return toCpnResponses(saveCpn, patientDetails);
	}
	
	
	// Liste de toutes les CPN
	public List<CpnReponse> listerCpn() {
	    return versReponses(cpnRepo.findAll());
	}
	// Recherche des CPN par mot-clé
	public List<CpnReponse> rechercherParMotCle(String motCle) {

	    if (motCle == null || motCle.isBlank()) {
	        return listerCpn();
	    }

	    String mc = motCle.trim().toLowerCase(Locale.ROOT);

	    return versReponses(cpnRepo.findAllAndConjoint())
	            .stream()
	            .filter(r ->
	                    contient(r.getEthnie(), mc)
	                    || contient(r.getPatiePr(), mc)
	                    || contient(r.getInstrP(), mc)
	                    || contient(r.getStatusV(), mc)
	                    || contient(Objects.toString(r.getGestite(), null), mc)
	                    || (r.getPatientDetails() != null
	                        && (contient(r.getPatientDetails().getPnom(), mc)
	                            || contient(r.getPatientDetails().getPrenom(), mc)))
	            )
	            .toList();
	}

	private boolean contient(String valeur, String mc) {
	    return valeur != null && valeur.toLowerCase(Locale.ROOT).contains(mc);
	}

	// Liste des CPN d'un patient
	public List<CpnReponse> listerCpnParPatient(UUID pid) {
	    return versReponses(cpnRepo.findByPid(pid));
	}

	// Conversion d'une liste de CPN, avec un seul appel Feign par patient
	private List<CpnReponse> versReponses(List<Cpn> cpns) {
	    Map<UUID, CpnReponse.PatientDetails> cache = new HashMap<>();

	    return cpns.stream()
	            .map(cpn -> {
	                CpnReponse.PatientDetails details = cache.computeIfAbsent(
	                        cpn.getPid(), this::chargerPatientDetailsSafe);
	                return toCpnResponses(cpn, details);
	            })
	            .toList();
	}

	// Version tolérante : un patient injoignable ne doit pas faire échouer toute la liste
	private CpnReponse.PatientDetails chargerPatientDetailsSafe(UUID pid) {
	    try {
	        return chargerPatientDetails(pid);
	    } catch (Exception e) {
	        return new CpnReponse.PatientDetails(); // champs vides
	    }
	}

	private CpnReponse.PatientDetails chargerPatientDetails(UUID pid) {
		CpnReponse.PatientDetails details = new CpnReponse.PatientDetails();
		try {
			PatientReponse patient = patientFeignClient.afficheUnPatient(pid);
			if (patient != null) {
				details.setPnom(patient.getPnom());
				details.setPrenom(patient.getPrenom());
			}
		} catch (Exception e) {
			throw new RuntimeException("Impossible de charger le patient pid={}");
		}
		return details;
	}
	
	public CpnReponse modifierCpn(Long idCpn, CpnRequest cpnReq) {
	    Cpn cpn = cpnRepo.findById(idCpn)
	            .orElseThrow(() -> new RuntimeException("CPN introuvable avec id=" + idCpn));

	    // Seuls les champs modifiables sont mis à jour (bid et pid restent inchangés)
	    requeteToCpn(cpn, cpnReq);
	    Cpn saved = cpnRepo.save(cpn);

	    CpnReponse.PatientDetails details = chargerPatientDetailsSafe(saved.getPid());
	    return toCpnResponses(saved, details);
	}

	// Supprimer une CPN
	public void supprimerCpn(Long idCpn) {
	    Cpn cpn = cpnRepo.findById(idCpn)
	            .orElseThrow(() -> new RuntimeException("CPN introuvable avec id=" + idCpn));

	    // Règle métier : on ne supprime pas une CPN liée à un accouchement
	    if (cpn.getAccouchement() != null) {
	        throw new RuntimeException(
	                "Impossible de supprimer : cette CPN est liée à un accouchement.");
	    }

	    // Le conjoint est supprimé automatiquement (cascade ALL + orphanRemoval)
	    cpnRepo.delete(cpn);
	}
	public void requeteToCpn(Cpn cpn, CpnRequest cpnReq) {

		cpn.setGestite(cpnReq.getGestite());
		cpn.setInstrP(cpnReq.getInstrP());
		cpn.setEthnie(cpnReq.getEthnie());
		cpn.setPatiePr(cpnReq.getPatiePr());
		cpn.setStatusV(cpnReq.getStatusV());
	}

	public  CpnReponse toCpnResponse(Cpn cpn) {
		CpnReponse cpnReponse = new CpnReponse();
		cpnReponse.setIdCpn(cpn.getIdCpn());
		cpnReponse.setIdPatient(cpn.getPid());
		cpnReponse.setEthnie(cpn.getEthnie());
		cpnReponse.setGestite(cpn.getGestite());
		cpnReponse.setInstrP(cpn.getInstrP());
		cpnReponse.setPatiePr(cpn.getPatiePr());
		cpnReponse.setStatusV(cpn.getStatusV());
		return cpnReponse;
		

	}
	public CpnReponse toCpnResponses(Cpn cpn,
			CpnReponse.PatientDetails patientDetails) {
		CpnReponse cpnReponse = toCpnResponse(cpn);
		cpnReponse.setPatientDetails(patientDetails);
		return cpnReponse;
	}
}
