package fr.digi.hello.controleurs;

import fr.digi.hello.exceptionPersonal.FunctionalException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Gestionnaire global des exceptions de l'application.
 * <p>
 * Cette classe intercepte toutes les exceptions de type {@link FunctionalException}
 * dans l'application et renvoie une réponse normalisée au client HTTP.
 * </p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère les exceptions métier de type {@link FunctionalException}.
     * <p>
     * Retourne une réponse HTTP avec un code {@link HttpStatus#BAD_REQUEST} (400)
     * et un message décrivant l'erreur fonctionnelle.
     * </p>
     *
     * @param ex exception fonctionnelle levée
     * @return réponse HTTP contenant le message d'erreur au format {@link String}
     */
    @ExceptionHandler(FunctionalException.class)
    public ResponseEntity<String> handleFunctionalException(FunctionalException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
