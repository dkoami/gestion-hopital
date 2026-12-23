package sn.estm.service_maternite.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.estm.service_maternite.entities.StatutAccouchement;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccouchementRequest {
	private Long idCpn;   // facultatif
	private UUID pid;     // obligatoire si idCpn est absent
    private String medecinTr;
    private LocalDate dateEntr;
    private LocalDate dateSort;
    private StatutAccouchement status;
    private String dign;
    private String evolution;
    private String cause;
    private String rq;
    private String cgn;
}
