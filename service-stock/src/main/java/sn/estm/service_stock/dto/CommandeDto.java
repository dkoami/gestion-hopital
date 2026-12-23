package sn.estm.service_stock.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_stock.entities.Grossiste;
import sn.estm.service_stock.entities.LigneCommande;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CommandeDto {
  private Long cmid;
  private LocalDateTime date;
  private Grossiste grossiste;
  private List<LigneCommande> lignes = new ArrayList<>();
}
