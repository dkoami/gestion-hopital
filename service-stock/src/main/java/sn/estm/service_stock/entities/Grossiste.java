package sn.estm.service_stock.entities;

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
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_stock.jpaConverter.EncryptedLocalDateTimeConverter;
import sn.estm.service_stock.jpaConverter.EncryptedStringConverter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Grossiste {
   
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
	private Long gid;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
	private LocalDateTime dateCr;
	@Convert(converter = EncryptedLocalDateTimeConverter.class)
	private LocalDateTime dateM;
	@Convert(converter = EncryptedStringConverter.class)
	private String nomF;
	@JsonIgnore
	@OneToMany(mappedBy = "grossiste",fetch = FetchType.LAZY)
	private List<Commande> commande;
}
