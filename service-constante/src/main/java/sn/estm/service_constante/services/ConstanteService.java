package sn.estm.service_constante.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sn.estm.service_constante.client.BonReponse;
import sn.estm.service_constante.client.PatientReponse;
import sn.estm.service_constante.client.config.PatientFeignClient;
import sn.estm.service_constante.dto.ConstanteReponse;
import sn.estm.service_constante.dto.ConstanteRequete;
import sn.estm.service_constante.entities.Constante;
import sn.estm.service_constante.repositories.ConstanteRepository;

@Service
@RequiredArgsConstructor
public class ConstanteService {

	private final ConstanteRepository constanteRepo;
	private final PatientFeignClient patientFeignClient;

	public ConstanteReponse CreerConstante(UUID pid, ConstanteRequete constanteReq) {
		// Récupération des bons du patient via Feign Client
		List<BonReponse> bonliste = patientFeignClient.afficherListeBonPatient(pid);

		if (bonliste == null || bonliste.isEmpty()) {
			throw new RuntimeException("Aucun bon trouvé pour ce patient.");
		}
		Long bonIdLibre = null;
		// verifier si le dernier bon de consultation acheté est utilise pour la
		// la prise de constante
		for (BonReponse bon : bonliste) {
			boolean existBonConsult = constanteRepo.existsByBid(bon.getBid());
			if (!existBonConsult) {
				bonIdLibre = bon.getBid();
			}
		}

		if (bonIdLibre == null) {
			throw new RuntimeException("Tous les bons de ce patient ont déjà été utilisés.");
		}
		// Création et sauvegarde de la constante
		Constante constante = new Constante();
		constante.setBid(bonIdLibre);
		constante.setPid(pid);
		transferConstanteRequeteAConstante(constante, constanteReq);
		constante.setDateCr(LocalDateTime.now());
		constante.setDateM(LocalDateTime.now());
		Constante constanteSave = constanteRepo.save(constante);
		return transfertConstanteAconstanteResponse(constanteSave);
	}

	public List<ConstanteReponse> listeDesConstantePatient() {

		List<Constante> constanteList = constanteRepo.findAll();
		return constanteList.stream().map(constante -> {
			ConstanteReponse.PatientDetails patientDetails = null;
			UUID pid = constante.getPid();
			PatientReponse patient = patientFeignClient.afficherPatientMemeArchive(pid);
			if (patient == null) {
				throw new RuntimeException("patient non trouvé");
			}
			patientDetails = new ConstanteReponse.PatientDetails(patient.getPnom(), patient.getPrenom());
			return transfertConstanteAConstanteResponses(constante, patientDetails);

		}).collect(Collectors.toList());

	}

	public ConstanteReponse obtenirUneConstante(Long constid) {
		Constante constante = constanteRepo.findById(constid)
				.orElseThrow(() -> new RuntimeException("La constante avec l'ID " + constid + " n'existe pas"));

		PatientReponse patient = patientFeignClient.afficherPatientMemeArchive(constante.getPid());
		if (patient == null) {
			throw new RuntimeException("patient non trouvé");
		}
		ConstanteReponse.PatientDetails patientDetails = new ConstanteReponse.PatientDetails(patient.getPnom(),
				patient.getPrenom());

		return transfertConstanteAConstanteResponses(constante, patientDetails);
	}

	public void suprimerConstante(Long cid) {
		if (constanteRepo.findById(cid).isPresent()) {
			constanteRepo.deleteById(cid);
		} else {
			throw new RuntimeException("La consultation du patient avec l'ID de consultation " + cid + " n'existe pas");
		}
	}

	public List<ConstanteReponse> listeDesConstantePatient(String motCle) {
	    String mc = (motCle == null) ? "" : motCle.trim();

	    // Sans mot-clé : toutes les constantes
	    if (mc.isEmpty()) {
	        Map<UUID, PatientReponse> cache = new HashMap<>();   // évite de redemander le même patient
	        return constanteRepo.findAll().stream().map(constante -> {
	            PatientReponse patient = cache.computeIfAbsent(
	                    constante.getPid(), patientFeignClient::afficherPatientMemeArchive);
	            ConstanteReponse.PatientDetails details = (patient == null) ? null
	                    : new ConstanteReponse.PatientDetails(patient.getPnom(), patient.getPrenom());
	            return transfertConstanteAConstanteResponses(constante, details);
	        }).collect(Collectors.toList());
	    }

	    // Avec mot-clé : on cherche d'abord les patients
	    List<PatientReponse> patients = patientFeignClient.rechercherAvecArchives(mc);
	    if (patients == null || patients.isEmpty()) {
	        return List.of();
	    }

	    Map<UUID, PatientReponse> patientsParPid = patients.stream()
	            .collect(Collectors.toMap(PatientReponse::getPid, p -> p, (a, b) -> a));

	    // On ne charge que les constantes de ces patients
	    return constanteRepo.findByPidIn(patientsParPid.keySet()).stream().map(constante -> {
	        PatientReponse patient = patientsParPid.get(constante.getPid());
	        ConstanteReponse.PatientDetails details =
	                new ConstanteReponse.PatientDetails(patient.getPnom(), patient.getPrenom());
	        return transfertConstanteAConstanteResponses(constante, details);
	    }).collect(Collectors.toList());
	}
	public Optional<ConstanteReponse> miseAjourConstante(Long constid, ConstanteRequete constanteReq) {
		return constanteRepo.findById(constid).map(existeConstante -> {
			transferConstanteRequeteAConstante(existeConstante, constanteReq);
			existeConstante.setDateM(LocalDateTime.now());
			Constante constante = constanteRepo.save(existeConstante);
			return transfertConstanteAconstanteResponse(constante);
		});
	}

	public void transferConstanteRequeteAConstante(Constante constante, ConstanteRequete constanteReq) {
		constante.setPoids(constanteReq.getPoids());
		constante.setTaille(constanteReq.getTaille());
		constante.setTemp(constanteReq.getTemp());
		constante.setTension(constanteReq.getTension());

	}

	public ConstanteReponse transfertConstanteAconstanteResponse(Constante constante) {
		ConstanteReponse constanteReponse = new ConstanteReponse();
		constanteReponse.setConstid(constante.getConstid());
		constanteReponse.setBid(constante.getBid());
		constanteReponse.setPoids(constante.getPoids());
		constanteReponse.setTaille(constante.getTaille());
		constanteReponse.setTemp(constante.getTemp());
		constanteReponse.setTension(constante.getTension());
		constanteReponse.setDateCr(constante.getDateCr());
		constanteReponse.setDateM(constante.getDateM());
		return constanteReponse;
	}

	public ConstanteReponse transfertConstanteAConstanteResponses(Constante constante,
			ConstanteReponse.PatientDetails patientDetails) {
		ConstanteReponse constanteReponse = transfertConstanteAconstanteResponse(constante);
		constanteReponse.setPatientDetails(patientDetails);
		return constanteReponse;
	}
}
