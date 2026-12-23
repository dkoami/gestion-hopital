package sn.estm.service_maternite.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sn.estm.service_maternite.entities.Accouchement;

public interface AccouchementRepository extends JpaRepository<Accouchement, Long>{

	 List<Accouchement> findByPid(UUID pid);

	    @Query("""
	        SELECT DISTINCT a FROM Accouchement a
	        LEFT JOIN FETCH a.cpns
	        ORDER BY a.idAccouch DESC
	    """)
	    List<Accouchement> findAllAndCpns();
}
