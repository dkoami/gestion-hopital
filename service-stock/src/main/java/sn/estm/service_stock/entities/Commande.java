package sn.estm.service_stock.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_stock.Enum.StatusCommande;
import sn.estm.service_stock.jpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_stock.jpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cmid;

    @Convert(converter = EncryptedLocalDateTimeConverter.class)
    private LocalDateTime date;

    @ManyToOne
    @JoinColumn(name = "grossiste_id", nullable = false)
    private Grossiste grossiste;
    
    @JsonIgnore
    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();
    
   // @Enumerated(EnumType.STRING)
    @Column(length = 50)
    @Convert(converter = EncryptedStringConverter.class)
    private StatusCommande status;

}
