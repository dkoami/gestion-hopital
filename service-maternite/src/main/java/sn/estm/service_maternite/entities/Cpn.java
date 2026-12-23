package sn.estm.service_maternite.entities;

import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_maternite.jpaConverter.EncryptedIntegerConverter;
import sn.estm.service_maternite.jpaConverter.EncryptedStringConverter;

@Entity
@Table(name = "cpn")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cpn {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCpn;
	private UUID pid;
	private Long bid;
	@Convert(converter = EncryptedIntegerConverter.class)
    private Integer gestite;
	@Convert(converter = EncryptedStringConverter.class)
    private String ethnie;
	@Convert(converter = EncryptedStringConverter.class)
    private String patiePr;
	@Convert(converter = EncryptedStringConverter.class)
    private String instrP;
	@Convert(converter = EncryptedStringConverter.class)
    private String statusV;

    @OneToOne(mappedBy = "cpn", cascade = CascadeType.ALL, orphanRemoval = true)
    private Conjoint conjoint;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accouchement_id")
    private Accouchement accouchement;
}
