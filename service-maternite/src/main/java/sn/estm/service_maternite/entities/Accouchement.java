package sn.estm.service_maternite.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_maternite.jpaConverter.EncryptedEnumConverter;
import sn.estm.service_maternite.jpaConverter.EncryptedLocalDateConverter;
import sn.estm.service_maternite.jpaConverter.EncryptedStringConverter;

@Entity
@Table(name = "accouchement")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Accouchement {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAccouch;
	private UUID pid;
	@Convert(converter = EncryptedStringConverter.class)
    private String medecinTr;
	@Convert(converter = EncryptedLocalDateConverter.class)
    private LocalDate dateEntr;
	@Convert(converter = EncryptedLocalDateConverter.class)
    private LocalDate dateSort;

    //@Enumerated(EnumType.STRING)
	@Convert(converter = EncryptedEnumConverter.class)
    private StatutAccouchement statut;
    @Convert(converter = EncryptedStringConverter.class)
    private String dign;
    @Convert(converter = EncryptedStringConverter.class)
    private String evolution;
    @Convert(converter = EncryptedStringConverter.class)
    private String cause;
    @Convert(converter = EncryptedStringConverter.class)
    private String rq;
    @Convert(converter = EncryptedStringConverter.class)
    private String cgn;

    @OneToMany(mappedBy = "accouchement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cpn> cpns = new ArrayList<>();
}
