package sn.estm.service_stock.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sn.estm.service_stock.Enum.StatusCommande;
import sn.estm.service_stock.entities.LigneCommande;

@Repository
public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long>{
	List<LigneCommande> findByCommande_Status(StatusCommande status);
}
