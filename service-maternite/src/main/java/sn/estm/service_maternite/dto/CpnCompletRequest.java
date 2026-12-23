package sn.estm.service_maternite.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class CpnCompletRequest {

	 @Valid
	 @NotNull(message = "Les informations de la CPN sont obligatoires")
	 private CpnRequest cpn;

	 @Valid
	 @NotNull(message = "Les informations du conjoint sont obligatoires")
	 private ConjointRequest conjoint;
}
