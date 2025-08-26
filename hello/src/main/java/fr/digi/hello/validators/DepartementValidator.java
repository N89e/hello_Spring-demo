package fr.digi.hello.validators;

import fr.digi.hello.dto.DepartementDto;
import fr.digi.hello.exceptionPersonal.FunctionalException;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.util.Locale;

/**
 * Validateur personnalisé pour les {@link DepartementDto}.
 * <p>
 * Vérifie la validité des champs essentiels d’un département, à savoir :
 * <ul>
 *   <li>Le code du département ne doit pas être nul ou vide.</li>
 *   <li>Le nom du département ne doit pas être nul, vide, contenir des chiffres,
 *       commencer par un tiret, et doit avoir au moins 2 caractères.</li>
 * </ul>
 * </p>
 */
@Component
public class DepartementValidator implements Validator {

    private final MessageSource messageSource;

    public DepartementValidator(MessageSource messageSource){
        this.messageSource = messageSource;
    }
    /**
     * Indique si ce validateur peut s’appliquer à la classe donnée.
     *
     * @param clazz type de l’objet à valider
     * @return {@code true} si la classe est un {@link DepartementDto}, {@code false} sinon
     */
    @Override
    public boolean supports(Class<?> clazz) {
        return DepartementDto.class.isAssignableFrom(clazz);
    }

    /**
     * Valide un {@link DepartementDto}.
     * <p>
     * Ajoute des erreurs dans l'objet {@link Errors} en cas d'invalidité :
     * <ul>
     *   <li>Code département absent.</li>
     *   <li>Nom absent, contient des chiffres, commence par un tiret, ou trop court.</li>
     * </ul>
     * </p>
     *
     * @param target objet à valider (doit être de type {@link DepartementDto})
     * @param errors objet collectant les erreurs de validation
     */
    @Override
    public void validate(Object target, Errors errors) {
        DepartementDto departementDto = (DepartementDto) target;

        // Validation du code département
        if (departementDto.getCode() == null || departementDto.getCode().trim().isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("departement.code.empty", new Object[]{departementDto.getCode()}, locale);
            errors.rejectValue("code", "CodeDptVide", msg);
        }

        // Validation du nom de département
        if (departementDto.getNom() == null || departementDto.getNom().trim().isEmpty()) {
            errors.rejectValue("nom", "NomVide", "Le nom du département ne peut pas être vide");
        } else {
            String nomDept = departementDto.getNom().trim();

            // Vérifie la présence de chiffres dans le nom
            if (nomDept.matches(".*\\d.*")) {
                errors.rejectValue("nom", "FormatNomDepartement", "Le nom du département ne doit pas contenir de chiffres");
            }
            // Vérifie que le nom ne commence pas par un tiret
            else if (nomDept.startsWith("-")) {
                errors.rejectValue("nom", "FormatNomDepartement", "Le nom du département ne doit pas commencer par un tiret");
            }
            // Vérifie la longueur minimale du nom
            else if (nomDept.length() < 2) {
                errors.rejectValue("nom", "NomDepartementCourt", "Le nom du département doit contenir au moins 2 caractères");
            }
        }
    }
}
