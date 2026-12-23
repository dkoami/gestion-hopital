package sn.estm.service_stock.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_stock.jpaConverter.EncryptedBigDecimalConverter;
import sn.estm.service_stock.jpaConverter.EncryptedIntegerConverter;
import sn.estm.service_stock.jpaConverter.EncryptedStringConverter;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LigneCommande {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lcid;

    @Column(nullable = false)
    @Convert(converter = EncryptedIntegerConverter.class)
    private Integer qte;
    @Convert(converter = EncryptedBigDecimalConverter.class)
    private  Double prix;
    @Convert(converter = EncryptedBigDecimalConverter.class)
    private Double sousTotal;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cmid", nullable = false)
    @JsonIgnore
    private Commande commande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "prid", nullable = false)
    private Produit produit;
}
