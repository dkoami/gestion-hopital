package sn.estm.service_maternite.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import sn.estm.service_maternite.clients.config.PatientFeignClient;
import sn.estm.service_maternite.dto.AccouchementReponse;
import sn.estm.service_maternite.dto.AccouchementRequest;
import sn.estm.service_maternite.entities.Accouchement;
import sn.estm.service_maternite.entities.Cpn;
import sn.estm.service_maternite.entities.StatutAccouchement;
import sn.estm.service_maternite.exception.BadRequestException;
import sn.estm.service_maternite.exception.BonIntrouvableException;
import sn.estm.service_maternite.exception.BusinessException;
import sn.estm.service_maternite.exception.ServiceIndisponibleException;
import sn.estm.service_maternite.repositories.AccouchementRepository;
import sn.estm.service_maternite.repositories.CpnRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class AccouchementService {

	private final CpnRepository cpnRepo;
	private final AccouchementRepository accouchementRepo;
	private final PatientFeignClient patientFeignClient;

	public AccouchementReponse enregistrerAccouchement(AccouchementRequest req) {

		// 1. Vérifier la cohérence des dates de l'accouchement
		validerDates(req);

		// 2. Initialiser l'entité Accouchement avec les données reçues
		Accouchement accouchement = new Accouchement();
		requeteToAccouchement(accouchement, req);

		// Conserver l'identifiant de la CPN fournie pour la réponse
		Long idCpnFournie = null;

		if (req.getIdCpn() != null) {

			// ===== CAS 1 : ACCOUCHEMENT AVEC CPN =====

			// 3. Rechercher la CPN et vérifier son existence (404)
			Cpn base = cpnRepo.findById(req.getIdCpn())
					.orElseThrow(() -> new BonIntrouvableException("CPN introuvable avec id=" + req.getIdCpn()));

			// 4. Vérifier que le PID fourni correspond à celui de la CPN (409)
			if (req.getPid() != null && !req.getPid().equals(base.getPid())) {
				throw new BusinessException("Le pid fourni ne correspond pas à celui de la CPN.");
			}

			// 5. Vérifier qu'aucun accouchement n'est déjà associé à cette CPN (409)
			if (base.getAccouchement() != null) {
				throw new BusinessException("Un accouchement est déjà enregistré pour cette CPN.");
			}

			// 6. Récupérer toutes les CPN de la même grossesse (même pid + même gestité)
			List<Cpn> cpnsGrossesse = cpnRepo.findByPidAndGestite(base.getPid(), base.getGestite());

			// 7. Vérifier qu'aucune CPN de cette grossesse n'a déjà un accouchement (409)
			if (cpnsGrossesse.stream().anyMatch(c -> c.getAccouchement() != null)) {
				throw new BusinessException("Un accouchement est déjà enregistré pour cette grossesse.");
			}

			// 8. Vérifier l'absence d'un doublon exact (même patiente, même date d'entrée)
			verifierDoublonDate(base.getPid(), req.getDateEntr(), null);

			// 9. Associer l'accouchement à la patiente concernée
			accouchement.setPid(base.getPid());

			// 10. Associer toutes les CPN de la même grossesse au nouvel accouchement
			for (Cpn c : cpnsGrossesse) {
				accouchement.getCpns().add(c);
				c.setAccouchement(accouchement);
			}

			// 11. Conserver l'identifiant de la CPN initialement sélectionnée
			idCpnFournie = base.getIdCpn();

		} else {

			// ===== CAS 2 : ACCOUCHEMENT SANS CPN =====

			// 12. Le PID de la patiente est obligatoire (400)
			if (req.getPid() == null) {
				throw new BadRequestException("Le pid de la patiente est obligatoire lorsqu'aucune CPN n'est fournie.");
			}

			// 13. Vérifier que la patiente existe dans le microservice Patient (404 / 503)
			verifierPatienteExiste(req.getPid());

			// 14. Vérifier l'absence d'un doublon exact (même patiente, même date d'entrée)
			verifierDoublonDate(req.getPid(), req.getDateEntr(), null);

			// 15. Associer directement l'accouchement à la patiente
			accouchement.setPid(req.getPid());
		}

		// 16. Enregistrer l'accouchement et les CPN associées (cascade ALL)
		Accouchement saved = accouchementRepo.save(accouchement);

		// 17. Retourner les informations de l'accouchement enregistré
		return toAccouchementReponse(saved, idCpnFournie);
	}

	public AccouchementReponse modifierAccouchement(Long idAccouch, AccouchementRequest req) {

		Accouchement accouchement = accouchementRepo.findById(idAccouch)
				.orElseThrow(() -> new BonIntrouvableException("Accouchement introuvable avec id=" + idAccouch));

		validerDates(req);

		// On exclut l'accouchement lui-même de la comparaison
		verifierDoublonDate(accouchement.getPid(), req.getDateEntr(), idAccouch);

		// Le pid et les CPN liées ne sont pas modifiés ici
		requeteToAccouchement(accouchement, req);

		Accouchement saved = accouchementRepo.save(accouchement);

		Long idCpn = saved.getCpns().isEmpty() ? null : saved.getCpns().get(0).getIdCpn();
		return toAccouchementReponse(saved, idCpn);
	}
	public List<AccouchementReponse> listerAccouchements() {
		return accouchementRepo.findAll().stream().map(acc -> {
			Long idCpn = acc.getCpns().isEmpty() ? null : acc.getCpns().get(0).getIdCpn();
			return toAccouchementReponse(acc, idCpn);
		}).toList();
	}

	// ===================== Méthodes privées =====================

	private void validerDates(AccouchementRequest req) {
		if (req.getDateEntr() != null && req.getDateSort() != null && req.getDateSort().isBefore(req.getDateEntr())) {
			throw new BadRequestException("La date de sortie ne peut pas précéder la date d'entrée.");
		}
	}

	/**
	 * Refuse uniquement un doublon exact : même patiente, même date d'entrée. Aucun
	 * délai minimum entre deux accouchements. dateEntr est chiffrée : on charge par
	 * pid et on compare en Java.
	 *
	 * @param idAExclure id de l'accouchement à ignorer (cas de la modification), ou
	 *                   null
	 */
	private void verifierDoublonDate(UUID pid, LocalDate dateEntr, Long idAExclure) {
		if (pid == null || dateEntr == null) {
			return;
		}

		boolean doublon = accouchementRepo.findByPid(pid).stream()
				.filter(a -> idAExclure == null || !idAExclure.equals(a.getIdAccouch()))
				.anyMatch(a -> dateEntr.equals(a.getDateEntr()));

		if (doublon) {
			throw new BusinessException("Un accouchement est déjà enregistré pour cette patiente à cette date.");
		}
	}

	/**
	 * Vérifie l'existence de la patiente dans le service Patient.
	 * 404 si introuvable, 503 si le service patient est indisponible.
	 */
	private void verifierPatienteExiste(UUID pid) {
		try {
			if (patientFeignClient.afficheUnPatient(pid) == null) {
				throw new BonIntrouvableException("Patiente introuvable pid=" + pid);
			}
		} catch (FeignException.NotFound e) {
			throw new BonIntrouvableException("Patiente introuvable pid=" + pid);
		} catch (FeignException e) {
			throw new ServiceIndisponibleException("Le service patient est indisponible, réessayez plus tard.");
		}
	}

	public List<AccouchementReponse> rechercherParMotCle(String motCle) {

	    if (motCle == null || motCle.isBlank()) {
	        return listerAccouchements();
	    }

	    String mc = motCle.trim().toLowerCase(Locale.ROOT);

	    return accouchementRepo.findAllAndCpns()
	            .stream()
	            .filter(acc ->
	                    contient(acc.getMedecinTr(), mc)
	                    || contient(acc.getDign(), mc)
	                    || contient(acc.getEvolution(), mc)
	                    || contient(acc.getCause(), mc)
	                    || contient(acc.getRq(), mc)
	                    || contient(acc.getCgn(), mc)
	            )
	            .map(acc -> {
	                Long idCpn = acc.getCpns().isEmpty()
	                        ? null
	                        : acc.getCpns().get(0).getIdCpn();

	                return toAccouchementReponse(acc, idCpn);
	            })
	            .toList();
	}

	private boolean contient(String valeur, String motCle) {

	    return valeur != null
	            && valeur.toLowerCase(Locale.ROOT).contains(motCle);
	}
	public AccouchementReponse detailAccouchement(Long idAccouch) {

		Accouchement accouchement = accouchementRepo.findById(idAccouch)
				.orElseThrow(() -> new BonIntrouvableException("Accouchement introuvable avec id=" + idAccouch));

		Long idCpn = accouchement.getCpns().isEmpty() ? null : accouchement.getCpns().get(0).getIdCpn();
		return toAccouchementReponse(accouchement, idCpn);
	}
	
	private void requeteToAccouchement(Accouchement acc, AccouchementRequest req) {
		acc.setMedecinTr(req.getMedecinTr());
		acc.setDateEntr(req.getDateEntr());
		acc.setDateSort(req.getDateSort());
		acc.setStatut(StatutAccouchement.fin);
		// Statut envoyé par le front ; à défaut, déduit de la date de sortie
		/*
		 * if (req.getStatus() != null) { acc.setStatut(req.getStatus()); } else {
		 * acc.setStatut(req.getDateSort() != null ? StatutAccouchement.fin :
		 * StatutAccouchement.en_cours); }
		 */
		acc.setDign(req.getDign());
		acc.setEvolution(req.getEvolution());
		acc.setCause(req.getCause());
		acc.setRq(req.getRq());
		acc.setCgn(req.getCgn());
	}

	private AccouchementReponse toAccouchementReponse(Accouchement acc, Long idCpn) {
	    AccouchementReponse rep = new AccouchementReponse();

	    rep.setIdAccouch(acc.getIdAccouch());
	    rep.setIdCpn(idCpn);
	    rep.setPid(acc.getPid());

	    rep.setMedecinTr(acc.getMedecinTr());
	    rep.setDateEntr(acc.getDateEntr());
	    rep.setDateSort(acc.getDateSort());
	    rep.setStatus(acc.getStatut());
	    rep.setDign(acc.getDign());
	    rep.setEvolution(acc.getEvolution());
	    rep.setCause(acc.getCause());
	    rep.setRq(acc.getRq());
	    rep.setCgn(acc.getCgn());
	    return rep;
	}
}