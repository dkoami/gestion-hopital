package sn.estm.service_stock.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Convert;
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
import sn.estm.service_stock.jpaConverter.EncryptedBigDecimalConverter;
import sn.estm.service_stock.jpaConverter.EncryptedIntegerConverter;
import sn.estm.service_stock.jpaConverter.EncryptedLocalDateConverter;
import sn.estm.service_stock.jpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Produit {

	 @Id
	 @GeneratedValue(strategy = GenerationType.AUTO)
	 private Long prid;
	 @Convert(converter = EncryptedStringConverter.class)
	 private String nomMed;
	 @Convert(converter = EncryptedBigDecimalConverter.class)
	 private BigDecimal prix;
	 @Convert(converter = EncryptedIntegerConverter.class)
	 private Integer qte;
	 @Convert(converter = EncryptedStringConverter.class)
	 private Boolean active=true;
	 @ManyToOne
	 @JoinColumn(name = "categori_id")
	 private Categori categori;
	 @Convert(converter = EncryptedLocalDateConverter.class)
	 private LocalDate date;
	 
	 @OneToMany(mappedBy = "produit")
	 @JsonIgnore
	 private List<ArticleVente> articleVentes;
	 @OneToMany(mappedBy = "produit")
	 @JsonIgnore 
	 private List<LigneCommande> lignesCommande = new ArrayList<>();
}
