// [Comun] transforma erorile din baza de date in raspunsuri 409
package HospitalStaffScheduling.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// Prinde erorile din TOATE controllerele intr-un singur loc.
// Exemplu: stergi un angajat care are concedii -> MySQL refuza (cheie straina).
// Fara clasa asta, clientul ar primi 500 "Internal Server Error" fara explicatie.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException e) {
        Map<String, Object> body = Map.of(
                "status", 409,
                "error", "Conflict",
                "message", "This record is used by other data and cannot be changed or deleted"
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
