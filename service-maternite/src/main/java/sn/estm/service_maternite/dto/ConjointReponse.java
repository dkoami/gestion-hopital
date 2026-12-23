package sn.estm.service_maternite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConjointReponse {
	private Long idConj;
    private Long idCpn;
    private String nomEp;
    private Integer enfV;
    private Integer enfM;
    private String instrc;
    private String prof;
}
