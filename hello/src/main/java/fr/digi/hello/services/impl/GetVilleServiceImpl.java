package fr.digi.hello.services.impl;

import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Departement;
import fr.digi.hello.items.Ville;
import fr.digi.hello.repository.DepartementRepository;
import fr.digi.hello.repository.VilleRepository;
import fr.digi.hello.services.GetVilleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Primary;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Service métier pour la gestion des {@link Ville}.
 * <p>
 * Fournit des méthodes pour rechercher des villes par identifiant, nom, critères de population,
 * ou selon leur département, avec gestion des exceptions fonctionnelles.
 * </p>
 */
@Service
@Primary
public class GetVilleServiceImpl implements GetVilleService {

    private final VilleRepository villeRepository;
    private final DepartementRepository departementRepository;
    private final MessageSource messageSource;
    /**
     * Constructeur avec injection des repositories nécessaires.
     *
     * @param villeRepository      repository pour accéder aux données des villes
     * @param departementRepository repository pour accéder aux départements
     */
    public GetVilleServiceImpl(VilleRepository villeRepository, DepartementRepository departementRepository, MessageSource messageSource) {
        this.villeRepository = villeRepository;
        this.departementRepository = departementRepository;
        this.messageSource = messageSource;
    }

    /**
     * Récupère toutes les villes existantes.
     *
     * @return liste de toutes les {@link Ville}
     */
    @Operation(summary = "Récupère la liste de toutes les villes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des villes au format JSON",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class)))
    })
    @Override
    public List<Ville> extractVilles() {
        return villeRepository.findAll();
    }

    /**
     * Recherche une ville par son identifiant.
     *
     * @param id identifiant unique de la ville
     * @return ville trouvée ou {@code null} si aucune trouvée
     */
    @Override
    public Ville extractVille(Long id) {
        return villeRepository.findById(id).orElse(null);
    }

    /**
     * Recherche les villes dont le nom commence par le préfixe donné (sensible à la casse).
     *
     * @param nom préfixe du nom recherché
     * @return liste des villes correspondantes
     * @throws FunctionalException si aucune ville trouvée
     */
    @Override
    public List<Ville> findByNomStartingWith(String nom) throws FunctionalException {
        List<Ville> villes = villeRepository.findByNomStartingWith(nom);
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.notfound", new Object[]{nom}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }

    /**
     * Recherche les villes dont la population est strictement supérieure à une valeur minimale.
     *
     * @param min population minimale exclue
     * @return liste des villes correspondantes
     * @throws FunctionalException si aucune ville trouvée
     */
    @Override
    public List<Ville> findByPopulationGreaterThan(int min) throws FunctionalException {
        List<Ville> villes = villeRepository.findByNbHabitantsGreaterThanOrderByNbHabitantsDesc(min);
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.population.min", new Object[]{min}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }

    /**
     * Recherche les villes dont la population est comprise entre une valeur minimale et maximale.
     *
     * @param min borne minimale incluse
     * @param max borne maximale incluse
     * @return liste des villes correspondantes
     * @throws FunctionalException si aucune ville trouvée ou plage invalide
     */
    @Override
    public List<Ville> findByPopulationBetween(int min, int max) throws FunctionalException {
        if (min > max) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.population.range.invalid", new Object[]{min, max}, locale);
            throw new FunctionalException(msg);
        }
        List<Ville> villes = villeRepository.findByNbHabitantsBetweenOrderByNbHabitantsDesc(min, max);
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.population.range.empty", new Object[]{min, max}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }

    /**
     * Recherche les villes d’un département donné par son code, dont la population est supérieure à un minimum.
     *
     * @param codeDepartement code du département
     * @param min            population minimale exclue
     * @return liste des villes correspondantes
     * @throws FunctionalException si aucune ville trouvée
     * @throws RuntimeException    si le département n’est pas trouvé
     */
    @Override
    public List<Ville> findByDepartementAndPopulationGreaterThan(String codeDepartement, int min) throws FunctionalException {
        Departement dept = departementRepository.findByCode(codeDepartement)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("departement.notfound", new Object[]{codeDepartement}, LocaleContextHolder.getLocale())
                ));
        List<Ville> villes = villeRepository.findByDepartementAndNbHabitantsGreaterThanOrderByNbHabitantsDesc(dept, min);
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.population.min.departement", new Object[]{min, codeDepartement}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }

    /**
     * Recherche les villes d’un département donné par son code, dont la population est comprise entre min et max.
     *
     * @param codeDepartement code du département
     * @param min            borne minimale incluse
     * @param max            borne maximale incluse
     * @return liste des villes correspondantes
     * @throws FunctionalException si aucune ville trouvée ou plage invalide
     * @throws RuntimeException    si le département n’est pas trouvé
     */
    @Override
    public List<Ville> findByDepartementAndPopulationBetween(String codeDepartement, int min, int max) throws FunctionalException {
        if (min > max) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.population.range.invalid", new Object[]{min, max}, locale);
            throw new FunctionalException(msg);
        }
        Departement dept = departementRepository.findByCode(codeDepartement)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("departement.notfound", new Object[]{codeDepartement}, LocaleContextHolder.getLocale())
                ));
        List<Ville> villes = villeRepository.findByDepartementAndNbHabitantsBetweenOrderByNbHabitantsDesc(dept, min, max);
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.population.range.departement.empty", new Object[]{min, max, codeDepartement}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }

    /**
     * Récupère les n villes les plus peuplées d’un département donné.
     *
     * @param codeDepartement code du département
     * @param n              nombre de villes à retourner
     * @return liste des villes correspondantes
     * @throws FunctionalException si aucune ville trouvée
     * @throws RuntimeException    si le département n’est pas trouvé
     */
    @Override
    public List<Ville> findTopNVillesByDepartement(String codeDepartement, int n) throws FunctionalException {
        Departement dept = departementRepository.findByCode(codeDepartement)
                .orElseThrow(() -> new RuntimeException(
                        messageSource.getMessage("departement.notfound", new Object[]{codeDepartement}, LocaleContextHolder.getLocale())
                ));
        List<Ville> villes = villeRepository.findTopNVillesByDepartementOrderByNbHabitantsDesc(dept, Pageable.ofSize(n));
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.topn.empty", new Object[]{n, codeDepartement}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }

    /**
     * Recherche paginée de toutes les villes.
     *
     * @param pageable paramètres de pagination (page, taille)
     * @return page de villes correspondante
     * @throws FunctionalException si aucune ville trouvée dans la page demandée
     */
    @Override
    public Page<Ville> findAllPaged(Pageable pageable) throws FunctionalException {
        Page<Ville> villes = villeRepository.findAll(pageable);
        if (villes.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("ville.page.empty", new Object[]{pageable}, locale);
            throw new FunctionalException(msg);
        }
        return villes;
    }
}
