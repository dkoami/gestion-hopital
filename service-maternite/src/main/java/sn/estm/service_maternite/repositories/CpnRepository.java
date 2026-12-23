package sn.estm.service_maternite.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import sn.estm.service_maternite.entities.Cpn;

public interface CpnRepository extends JpaRepository<Cpn, Long>{

	   List<Cpn> findByPid(UUID pid);
	   boolean existsByBid(Long bid);
       List<Cpn> findByPidAndGestite(UUID pid, Integer gestite);
       @Query("""
    		    SELECT c FROM Cpn c
    		    LEFT JOIN FETCH c.accouchement
    		    LEFT JOIN FETCH c.conjoint
    		    ORDER BY c.idCpn DESC
    		""")
	   List<Cpn> findAllAndConjoint();

}
