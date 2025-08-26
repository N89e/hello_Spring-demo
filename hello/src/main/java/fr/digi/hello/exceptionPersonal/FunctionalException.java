package fr.digi.hello.exceptionPersonal;

/**
 * Exception fonctionnelle personnalisée utilisée pour signaler
 * des erreurs métier (règles de gestion non respectées,
 * incohérences dans les données, ressources introuvables, etc.).
 * <p>
 * Elle diffère des exceptions techniques (ex. erreurs de base de données,
 * problèmes réseau, etc.) et permet un traitement spécifique dans
 * les contrôleurs grâce au {@link org.springframework.web.bind.annotation.ExceptionHandler}
 * défini dans {@code GlobalExceptionHandler}.
 * </p>
 */
public class FunctionalException extends Exception {

    /**
     * Crée une nouvelle exception fonctionnelle avec un message spécifique.
     *
     * @param message description de l'erreur métier
     */
    public FunctionalException(String message) {
        super(message);
    }

    /**
     * Crée une nouvelle exception fonctionnelle avec un message et la cause originale.
     *
     * @param message description de l'erreur métier
     * @param cause   cause initiale (une autre exception)
     */
    public FunctionalException(String message, Throwable cause) {
        super(message, cause);
    }
}
