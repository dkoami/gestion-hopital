package sn.estm.service_maternite.entities;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_maternite.jpaConverter.EncryptedIntegerConverter;
import sn.estm.service_maternite.jpaConverter.EncryptedStringConverter;

@Entity
@Table(name = "conjoint")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Conjoint {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idConj;
	@Convert(converter = EncryptedStringConverter.class)
    private String nomEp;
	@Convert(converter = EncryptedIntegerConverter.class)
    private Integer enfV;
	@Convert(converter = EncryptedIntegerConverter.class)
    private Integer enfM;
	@Convert(converter = EncryptedStringConverter.class)
    private String instrc;
	@Convert(converter = EncryptedStringConverter.class)
    private String prof;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cpn", nullable = false, unique = true)
    private Cpn cpn;
}
