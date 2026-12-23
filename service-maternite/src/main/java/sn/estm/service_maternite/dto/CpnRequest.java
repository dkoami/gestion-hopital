package sn.estm.service_maternite.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CpnRequest {
    private UUID pid;
    private Integer gestite;
    private String ethnie;
    private String patiePr;
    private String instrP;
    private String statusV;
}
