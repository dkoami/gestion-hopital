package sn.estm.service_maternite.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConjointRequest {

	@NotBlank(message = "Le nom de l'époux est obligatoire")
    private String nomEp;
    @Min(0) 
    private Integer enfV;
    @Min(0) 
    private Integer enfM;
    private String instrc;
    private String prof;
}
