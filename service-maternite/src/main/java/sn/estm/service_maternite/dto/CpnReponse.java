package sn.estm.service_maternite.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CpnReponse {
    private Long idCpn;
    private UUID idPatient;
    private Integer gestite;
    private String ethnie;
    private String patiePr;
    private String instrP;
    private String statusV;
    private PatientDetails patientDetails;
    @Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class PatientDetails {
		private String pnom;
		private String prenom;
		private Integer num;
    }
}
