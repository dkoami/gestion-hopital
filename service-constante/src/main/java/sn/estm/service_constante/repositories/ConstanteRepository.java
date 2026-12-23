package sn.estm.service_constante.repositories;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sn.estm.service_constante.entities.Constante;

@Repository
public interface ConstanteRepository extends JpaRepository<Constante, Long>{
	boolean existsByBid(Long bid);
	List<Constante> findByPidIn(Collection<UUID> pids);
}
