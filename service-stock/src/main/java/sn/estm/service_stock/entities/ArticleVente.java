package sn.estm.service_stock.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_stock.jpaConverter.EncryptedBigDecimalConverter;
import sn.estm.service_stock.jpaConverter.EncryptedIntegerConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ArticleVente {

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long aid;
	private String sessionId;
	@Convert(converter = EncryptedBigDecimalConverter.class)
    private BigDecimal prix;
	@Convert(converter = EncryptedBigDecimalConverter.class)
    private BigDecimal sousTotal;
	@Convert(converter = EncryptedIntegerConverter.class)
    private Integer qte;
    @ManyToOne
    @JoinColumn(name = "produit_id")
    private Produit produit;
    @ManyToOne
    @JoinColumn(name = "vente_id")
    private Vente vente;
}
