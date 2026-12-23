package sn.estm.service_maternite.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import sn.estm.service_maternite.entities.Conjoint;

public interface ConjointRepository extends JpaRepository<Conjoint, Long>{

	boolean existsByCpn_IdCpn(Long idCpn);
	Optional<Conjoint> findByCpn_IdCpn(Long idCpn);
	@Query("""
		    SELECT c FROM Conjoint c
		    JOIN FETCH c.cpn
		    ORDER BY c.idConj DESC
		""")
		List<Conjoint> findAllAndCpn();

}
