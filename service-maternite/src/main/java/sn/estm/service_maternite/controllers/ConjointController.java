
package sn.estm.service_maternite.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import sn.estm.service_maternite.dto.ConjointReponse;
import sn.estm.service_maternite.dto.ConjointRequest;
import sn.estm.service_maternite.services.ConjointService;

@RestController
@RequestMapping("/api/cpn")
@RequiredArgsConstructor
public class ConjointController {

    private final ConjointService conjointService;

    @PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
    @PostMapping("/conjoint/{idCpn}")
    public ResponseEntity<ConjointReponse> enregistrer(
            @PathVariable Long idCpn,
            @RequestBody ConjointRequest request) {

        ConjointReponse rep =
                conjointService.enregistrerConjoint(idCpn, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(rep);
    }

    @PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
    @GetMapping("/conjoints/recherche")
    public List<ConjointReponse> rechercher(@RequestParam(required = false) String motCle) {
        return conjointService.rechercherParMotCle(motCle);
    }
    @PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
    @PutMapping("/conjoints/{idConj}")
    public ResponseEntity<ConjointReponse> modifier(
            @PathVariable Long idConj,
            @RequestBody ConjointRequest request) {

        ConjointReponse rep =
                conjointService.modifierConjoint(idConj, request);

        return ResponseEntity.ok(rep);
    }
    @PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
    @GetMapping("/conjoint/cpn/{idCpn}")
    public ResponseEntity<ConjointReponse> afficherParCpn(@PathVariable Long idCpn) {
        return ResponseEntity.ok(conjointService.afficherConjointParCpn(idCpn));
    }
    @PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
    @GetMapping("/conjoint")
    public List<ConjointReponse> lister() {
        return conjointService.listerConjoints();
    }

    @PreAuthorize("hasAnyRole('USER_MATERNITE','ADMIN')")
    @GetMapping("/conjoint/{idConj}")
    public ResponseEntity<ConjointReponse> afficherConjoint(
            @PathVariable Long idConj) {

        return ResponseEntity.ok(conjointService.afficherConjoint(idConj));
    }
}
