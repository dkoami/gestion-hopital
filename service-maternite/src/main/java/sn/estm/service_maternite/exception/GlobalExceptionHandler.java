package sn.estm.service_maternite.exception;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BonIntrouvableException.class)
    public ResponseEntity<Map<String, Object>> handleBonIntrouvable(
            BonIntrouvableException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", 404,
                "message", ex.getMessage()
        ));
    }
 // 400 : requête invalide (pid manquant, dates incohérentes)
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException ex) {
        return reponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // 400 : JSON illisible (enum, UUID ou date invalide)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleJsonInvalide(HttpMessageNotReadableException ex) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Requête invalide : vérifiez le format des champs (dates, statut, identifiant).");
    }

    // 409 : conflit métier (doublon, CPN déjà liée)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException ex) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    // 503 : service patient indisponible
    @ExceptionHandler(ServiceIndisponibleException.class)
    public ResponseEntity<Map<String, Object>> handleIndisponible(ServiceIndisponibleException ex) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> reponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "message", message != null ? message : status.getReasonPhrase()
        ));
    }
}