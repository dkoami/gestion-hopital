package sn.estm.service_consultation.services;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import sn.estm.service_consultation.Enums.StatutSejour;
import sn.estm.service_consultation.client.config.PatientFeignClient;
import sn.estm.service_consultation.clients.PatientReponse;
import sn.estm.service_consultation.dto.MedicamentReponse;
import sn.estm.service_consultation.dto.PatientHospitaliseDTO;
import sn.estm.service_consultation.dto.RendezVousReponse;
import sn.estm.service_consultation.dto.SejourReponse;
import sn.estm.service_consultation.dto.SejourRequete;
import sn.estm.service_consultation.entities.Consultation;
import sn.estm.service_consultation.entities.Sejour;
import sn.estm.service_consultation.exception.SejourDejaExistantException;
import sn.estm.service_consultation.repositories.ConsultationRepository;
import sn.estm.service_consultation.repositories.SejourRepository;

@Service
@RequiredArgsConstructor
public class SejourService {


	private final ResourceLoader resourceLoader;
	private final PatientFeignClient patientFeignClient;
	private final ConsultationRepository consultationRepo;
	private final SejourRepository sejourRepo;

	public SejourReponse creerSejour(SejourRequete sejourRequete) {

	    if (sejourRequete.getConsultation() == null
	            || sejourRequete.getConsultation().getCid() == null
	            || sejourRequete.getConsultation().getPid() == null) {
	        throw new RuntimeException("Consultation du patient introuvable.");
	    }

	    Long cid = sejourRequete.getConsultation().getCid();

	    if (sejourRepo.existsByConsultationCid(cid)) {
	        throw new SejourDejaExistantException(
	            "Un séjour existe déjà pour cette consultation."
	        );
	    }
	    Consultation consultation = consultationRepo.findById(cid)
	        .orElseThrow(() ->
	            new RuntimeException(
	                "Consultation introuvable avec l'id : " + cid
	            )
	        );

	    UUID pid = consultation.getPid();
	    PatientReponse patient = patientFeignClient.afficherPatientMemeArchive(pid);
	    if (patient == null) {
	        throw new RuntimeException("Patient non trouvé.");
	    }

	    Sejour sejour = new Sejour();
	    sejour.setConsultation(consultation);
	    sejour.setDateCr(LocalDate.now());
	    sejour.setDateSortie(null);
	    sejour.setStatut(StatutSejour.EN_COURS);

	    transferSejourRequeteAsejour(sejour, sejourRequete);
	    Sejour saveSejour = sejourRepo.save(sejour);
	    return transfertSejourAsejourResponse(saveSejour);
	}

	public List<SejourReponse> listeSejour() {
		return sejourRepo.findAll().stream().map(sejour -> {
			// Vérification de sécurité sur la consultation et le PID
			if (sejour.getConsultation() == null || sejour.getConsultation().getPid() == null) {
				throw new RuntimeException("Consultation ou patient non trouvé pour le séjour ID : " + sejour.getSid());
			}

			UUID pid = sejour.getConsultation().getPid();
			PatientReponse patient = patientFeignClient. afficherPatientMemeArchive(pid);

			SejourReponse.PatientDetails patientDetails = new SejourReponse.PatientDetails();
			patientDetails.setPnom(patient.getPnom());
			patientDetails.setPrenom(patient.getPrenom());

			return transfertSejourAsejourResponses(sejour, patientDetails);
		}).collect(Collectors.toList());
	}

	public SejourReponse afficherUnSejour(Long sid) {

		Sejour sejour = sejourRepo.findById(sid)
				.orElseThrow(() -> new RuntimeException("Le séjour avec l'ID " + sid + " n'existe pas."));

		if (sejour.getConsultation() == null || sejour.getConsultation().getPid() == null) {
			throw new RuntimeException("Consultation ou patient introuvable pour ce séjour.");
		}

		PatientReponse patient = patientFeignClient. afficherPatientMemeArchive(sejour.getConsultation().getPid());

		if (patient == null) {
			throw new RuntimeException("Patient introuvable.");
		}

		SejourReponse.PatientDetails patientDetails = new SejourReponse.PatientDetails();
		patientDetails.setPnom(patient.getPnom());
		patientDetails.setPrenom(patient.getPrenom());

		return transfertSejourAsejourResponses(sejour, patientDetails);
	}

	public SejourReponse terminerSejour(Long sid) {

		Sejour sejour = sejourRepo.findById(sid)
				.orElseThrow(() -> new RuntimeException("Le séjour avec l'ID " + sid + " n'existe pas."));

		if (sejour.getStatut() == StatutSejour.TERMINE) {
			throw new RuntimeException("Ce séjour est déjà terminé.");
		}

		if (sejour.getStatut() == StatutSejour.ANNULE) {
			throw new RuntimeException("Impossible de terminer un séjour annulé.");
		}

		LocalDate maintenant = LocalDate.now();

		sejour.setStatut(StatutSejour.TERMINE);
		sejour.setDateSortie(maintenant);

		Sejour sejourEnregistre = sejourRepo.save(sejour);

		return transfertSejourAsejourResponse(sejourEnregistre);
	}

	 /**
     * Annuler un séjour qui n'est pas encore terminé.
     */
    public SejourReponse annulerSejour(Long sid) {

        Sejour sejour = sejourRepo.findById(sid)
                .orElseThrow(() -> new RuntimeException(
                        "Le séjour avec l'ID " + sid + " n'existe pas."));

        if (sejour.getStatut() == StatutSejour.TERMINE) {
            throw new RuntimeException(
                    "Impossible d'annuler un séjour déjà terminé.");
        }

        if (sejour.getStatut() == StatutSejour.ANNULE) {
            throw new RuntimeException(
                    "Ce séjour est déjà annulé.");
        }

        sejour.setStatut(StatutSejour.ANNULE);
        Sejour sejourEnregistre = sejourRepo.save(sejour);

        return transfertSejourAsejourResponse(sejourEnregistre);
    }

    

    
	public void suprimerSejour(long sid) {
		if (sejourRepo.findById(sid).isPresent()) {
			sejourRepo.deleteById(sid);
		} else {
			throw new RuntimeException("Le sejour avec l'ID " + sid + " n'existe pas");
		}
	}
	
	public PatientHospitaliseDTO afficherDetailsPatientHospitalise(Long sid) { 
		Sejour sejour=sejourRepo.findById(sid)
				.orElseThrow(()->
					new RuntimeException("sejour introuvable"+sid)
				);
		 if (sejour.getConsultation() == null) {
	            throw new RuntimeException(
	                "Aucune consultation associée à ce séjour."
	            );
	        }
		 Consultation consultation= sejour.getConsultation();
		 
		 // chargement du sejour dans la dto
		 PatientHospitaliseDTO dto = new PatientHospitaliseDTO();
		 dto.setDateCrSej(sejour.getDateCr());
		 dto.setDateSortie(sejour.getDateSortie());
		 dto.setStatut(sejour.getStatut());
		 
		 // chargement du consultation dans la dto
		 dto.setCid(consultation.getCid());
		 dto.setSymp(consultation.getSymp());
		 dto.setDiagn(consultation.getDiagn());
		 dto.setDateCr(consultation.getDateCr());
		 
		 //chargement du patient dans la dto
		 UUID pid= consultation.getPid();
		 PatientReponse patient = patientFeignClient.afficherPatientMemeArchive(pid);
		 dto.setNum(patient.getNum());
		 dto.setNom(patient.getPnom());
		 dto.setPrenom(patient.getPrenom());
		 
		 //chargement du Médicaments prescrits dans la dto
		 
		 dto.setMedicaments(
				    consultation.getMedicaments().stream()
				        .map(m -> {
				            MedicamentReponse mediDto = new MedicamentReponse();
				            mediDto.setMedNom(m.getMedNom());
				            mediDto.setDose(m.getDose());
				            return mediDto;
				        })
				        .toList()
				);
		 dto.setRendezVous(
				 consultation.getRendezVous().stream()
				         .map(r->{
				            RendezVousReponse rendDto= new RendezVousReponse();
				            rendDto.setDebut(r.getDebut());
				            rendDto.setFin(r.getFin());
				            rendDto.setStatus(r.getStatus());
				            rendDto.setTexte(r.getTexte());
				            return rendDto;
				             }).toList()		 
				 );
		return dto;   
	}
	

public byte[] genererOrdonnance(PatientHospitaliseDTO dto) throws Exception {

    Resource resource = resourceLoader.getResource(
        "classpath:reports/ordonnance.jrxml"
    );

    if (!resource.exists()) {
        throw new IllegalStateException(
            "Le fichier /reports/ordonnance.jrxml est introuvable dans le classpath."
        );
    }

    try (InputStream rapportSource = resource.getInputStream()) {

        JasperReport rapport =
            JasperCompileManager.compileReport(rapportSource);

        // Paramètres du patient
        Map<String, Object> parametres = new HashMap<>();

        parametres.put("nomPatient", dto.getNom());
        parametres.put("prenomPatient", dto.getPrenom());

        parametres.put(
            "numeroPatient",
            dto.getNum() == null ? "" : dto.getNum().toString()
        );

        // Conversion de la date en String
        String dateConsultation = "";

        if (dto.getDateCr() != null) {
            dateConsultation = dto.getDateCr().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            );
        }

        parametres.put("dateConsultation", dateConsultation);

        // Préparation des médicaments
        List<Map<String, Object>> medicaments =
            dto.getMedicaments() == null
                ? new java.util.ArrayList<>()
                : dto.getMedicaments().stream()
                    .map(m -> {
                        Map<String, Object> ligne = new HashMap<>();
                        ligne.put("medNom", m.getMedNom());
                        ligne.put("dose", m.getDose());
                        return ligne;
                    })
                    .collect(Collectors.toList());

        JRMapCollectionDataSource source =
            new JRMapCollectionDataSource(
                new java.util.ArrayList<Map<String, ?>>(
                    medicaments
                )
            );

        // Remplissage du rapport
        JasperPrint document = JasperFillManager.fillReport(
            rapport,
            parametres,
            source
        );

        // Génération du PDF
        return JasperExportManager.exportReportToPdf(document);

    } catch (Exception e) {
        System.err.println(
            "Erreur détaillée lors de la génération de l'ordonnance : "
                + e.getMessage()
        );

        e.printStackTrace();
        throw e;
    }
}

		public void transferSejourRequeteAsejour(Sejour sejour, SejourRequete sejourReq) {
		sejour.setDateCr(LocalDate.now());
		sejour.setConsultation(sejour.getConsultation());
	}

	public SejourReponse transfertSejourAsejourResponse(Sejour sejour) {
		SejourReponse sejourReponse = new SejourReponse();
		sejourReponse.setCid(sejour.getConsultation().getCid());
		sejourReponse.setSid(sejour.getSid());
		sejourReponse.setDateCr(sejour.getDateCr());
		sejourReponse.setDateSortie(sejour.getDateSortie());
		sejourReponse.setStatut(sejour.getStatut());
		return sejourReponse;
	}

	public SejourReponse transfertSejourAsejourResponses(Sejour sejour, SejourReponse.PatientDetails patientDetails) {

		SejourReponse sejourReponse = new SejourReponse();
		sejourReponse.setCid(sejour.getConsultation().getCid());
		sejourReponse.setSid(sejour.getSid());
		sejourReponse.setDateCr(sejour.getDateCr());
		sejourReponse.setDateSortie(sejour.getDateSortie());
		sejourReponse.setStatut(sejour.getStatut());
		sejourReponse.setPatientDetails(patientDetails);
		return sejourReponse;

	}
}
