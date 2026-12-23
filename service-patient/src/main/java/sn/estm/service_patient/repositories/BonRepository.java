package sn.estm.service_patient.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sn.estm.service_patient.entities.Bon;

public  interface  BonRepository extends JpaRepository<Bon,Long> {
	
	List<Bon> findByPatientPid(UUID pid);
	@Query("""
		    SELECT b FROM Bon b JOIN b.patient p
		    WHERE LOWER(b.designation) LIKE LOWER(CONCAT('%', :mc, '%'))
		       OR LOWER(b.nomPartiP)   LIKE LOWER(CONCAT('%', :mc, '%'))
		       OR LOWER(p.pnom)        LIKE LOWER(CONCAT('%', :mc, '%'))
		       OR LOWER(p.prenom)      LIKE LOWER(CONCAT('%', :mc, '%'))
		       OR LOWER(CAST(b.typeConsultation AS string)) LIKE LOWER(CONCAT('%', :mc, '%'))
		    ORDER BY b.dateCr DESC
		    """)
		List<Bon> rechercherParMotCle(@Param("mc") String mc);
}
