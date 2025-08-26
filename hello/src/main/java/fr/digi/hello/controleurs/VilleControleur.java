package fr.digi.hello.controleurs;

import fr.digi.hello.dto.VilleDto;
import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Departement;
import fr.digi.hello.items.Ville;
import fr.digi.hello.mappers.MapperUtil;
import fr.digi.hello.repository.DepartementRepository;
import fr.digi.hello.services.GetVilleService;
import fr.digi.hello.services.impl.GetVilleServiceImpl;
import fr.digi.hello.services.VilleService;
import fr.digi.hello.validators.VilleValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Contrôleur REST pour gérer les opérations sur les {@link Ville}.
 * <p>
 * Expose des endpoints permettant :
 * <ul>
 *   <li>La récupération des villes par critères</li>
 *   <li>La création d'une nouvelle ville</li>
 *   <li>La modification (par nom ou id)</li>
 *   <li>La suppression</li>
 * </ul>
 */
@RestController
@RequestMapping("/villes")
@Validated
public class VilleControleur implements VilleService {

    @Autowired
    private final VilleService villeService;
    @Autowired
    private final GetVilleService getVilleService;

    private final DepartementRepository departementRepository;
    private final VilleValidator villeValidator;

    /**
     * Constructeur injectant les dépendances nécessaires.
     *
     * @param villeService          service gérant les opérations métiers sur les villes
     * @param getVilleService       service dédié à la récupération des villes
     * @param departementRepository repository pour accéder aux départements
     * @param villeValidator        validateur personnalisé pour les villes
     */
    public VilleControleur(VilleService villeService,
                           GetVilleServiceImpl getVilleService,
                           DepartementRepository departementRepository,
                           VilleValidator villeValidator) {
        this.villeService = villeService;
        this.getVilleService = getVilleService;
        this.departementRepository = departementRepository;
        this.villeValidator = villeValidator;
    }

    /**
     * Récupère la liste de toutes les villes.
     *
     * @return Liste des villes sous forme de {@link VilleDto}
     */
    @Operation(summary = "Récupère la liste de toutes les villes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des villes au format JSON",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class)))
    })
    @GetMapping
    public List<VilleDto> getAllVilles() {
        List<Ville> villes = getVilleService.extractVilles();
        return villes.stream().map(MapperUtil::toVilleDto).toList();
    }

    /**
     * Export CSV des villes avec population strictement supérieure à une valeur minimale.
     *
     * <p>La méthode génère un fichier CSV nommé
     * "villes_population_min_{min}.csv" contenant les colonnes :</p>
     * <ul>
     *   <li>Nom</li>
     *   <li>Population</li>
     *   <li>Code Département</li>
     *   <li>Nom Département</li>
     * </ul>
     *
     * <p>Le fichier est envoyé en réponse HTTP en tant que pièce jointe à télécharger.</p>
     *
     * @param min Population minimale (exclue) des villes à exporter
     * @param response HttpServletResponse utilisé pour écrire le fichier CSV en sortie
     * @throws FunctionalException si aucune ville ne correspond au critère
     * @throws IOException en cas d'erreur lors de l'écriture de la réponse
     */
    @GetMapping("/export/csv/{min}")
    public void getByPopMin(@PathVariable int min, HttpServletResponse response) throws FunctionalException, IOException {
        List<Ville> villes = getVilleService.findByPopulationGreaterThan(min);
        String filename = "villes_population_min_" + min + ".csv";

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (PrintWriter writer = response.getWriter()) {
            writer.write('\uFEFF');
            writer.println("Nom;Population;Code Département;Nom Département");

            for (Ville ville : villes) {
                String line = String.format(
                        "\"%s\";%d;\"%s\";\"%s\"",
                        ville.getNom().replace("\"", "\"\""), // Échapper les guillemets doubles dans les noms
                        ville.getNbHabitants(),
                        ville.getDepartement().getCode(),
                        ville.getDepartement().getNom().replace("\"", "\"\"")
                );
                writer.println(line);
            }
        }
        response.flushBuffer();;
        }

    /**
     * Recherche des villes par début de nom.
     *
     * @param nom préfixe du nom de la ville
     * @return Liste des {@link Ville} correspondantes
     * @throws FunctionalException si une erreur métier survient
     */
    @GetMapping("/nom")
    public ResponseEntity<?> getByNom(@RequestParam String nom) throws FunctionalException {
        List<Ville> villes = getVilleService.findByNomStartingWith(nom);
        return ResponseEntity.ok(villes);
    }

    /**
     * Récupère les villes dont la population est supérieure à une valeur minimale.
     *
     * @param min population minimale
     * @return Liste des {@link Ville}
     * @throws FunctionalException si une erreur métier survient
     */
    @GetMapping("/popmin/{min}")
    public List<Ville> getByPopMin(@PathVariable int min) throws FunctionalException {
        List<Ville> villes = getVilleService.findByPopulationGreaterThan(min);
        return ResponseEntity.ok(villes).getBody();
    }

    /**
     * Récupère les villes dont la population est comprise entre une borne min et max.
     *
     * @param min population minimale
     * @param max population maximale
     * @return Liste des {@link Ville}
     * @throws FunctionalException si une erreur métier survient
     */
    @GetMapping("/poprange")
    public List<Ville> getByPopRange(@RequestParam int min, @RequestParam int max) throws FunctionalException {
        List<Ville> villes = getVilleService.findByPopulationBetween(min, max);
        return ResponseEntity.ok(villes).getBody();
    }

    /**
     * Récupère les villes d’un département dont la population est supérieure à une valeur donnée.
     *
     * @param code code du département
     * @param min  population minimale
     * @return Liste des {@link Ville}
     * @throws FunctionalException en cas d’erreur métier
     */
    @GetMapping("/departement/{code}/popmin")
    public List<Ville> getByDepartementAndPopMin(@PathVariable String code, @RequestParam int min) throws FunctionalException {
        List<Ville> villes = getVilleService.findByDepartementAndPopulationGreaterThan(code, min);
        return ResponseEntity.ok(villes).getBody();
    }

    /**
     * Récupère les villes d’un département dont la population est comprise dans un intervalle.
     *
     * @param code code du département
     * @param min  borne minimale
     * @param max  borne maximale
     * @return Liste des {@link Ville}
     * @throws FunctionalException en cas d’erreur métier
     */
    @GetMapping("/departement/{code}/poprange")
    public List<Ville> getByDepartementAndPopRange(@PathVariable String code, @RequestParam int min, @RequestParam int max) throws FunctionalException {
        List<Ville> villes = getVilleService.findByDepartementAndPopulationBetween(code, min, max);
        return ResponseEntity.ok(villes).getBody();
    }

    /**
     * Récupère les N villes les plus peuplées d’un département.
     *
     * @param code code du département
     * @param n    nombre de villes à retourner
     * @return Liste des {@link Ville} les plus peuplées
     * @throws FunctionalException si aucune ville n’est trouvée
     */
    @GetMapping("/departement/{code}/top")
    public List<Ville> getTopNVillesByDepartement(@PathVariable String code, @RequestParam int n) throws FunctionalException  {
        List<Ville> villes = getVilleService.findTopNVillesByDepartement(code, n);
        return ResponseEntity.ok(villes).getBody();
    }

    /**
     * Récupère la liste paginée des villes.
     *
     * @param page numéro de la page (0 par défaut)
     * @param size taille de la page (20 par défaut)
     * @return Une page d’objets {@link Ville}
     * @throws FunctionalException si une erreur survient
     */
    @GetMapping("/paged")
    public Page<Ville> getAllPaged(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size) throws FunctionalException  {
        Page<Ville> villes = getVilleService.findAllPaged(PageRequest.of(page, size));
        return ResponseEntity.ok(villes).getBody();
    }

    /**
     * Crée une nouvelle ville.
     * Valide les données reçues et vérifie l’existence du département associé.
     *
     * @param villeDto      données de la ville au format DTO
     * @param bindingResult résultat de la validation
     * @return Liste mise à jour des {@link VilleDto} ou erreurs de validation
     */
    @Operation(summary = "Crée une nouvelle ville")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste mise à jour des villes",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createVille(@Valid @RequestBody VilleDto villeDto, BindingResult bindingResult) {

        villeValidator.validate(villeDto, bindingResult);

        if (bindingResult.hasErrors()) {
            List<String> erreurs = bindingResult.getAllErrors()
                    .stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        // Vérifie l’existence du département
        Departement departement = departementRepository.findByCode(villeDto.getCodeDpt().trim())
                .orElse(null);
        if (departement == null && villeDto.getNomDepartement() != null) {
            departement = departementRepository.findByNom(villeDto.getNomDepartement().trim())
                    .orElse(null);
        }

        Ville ville = MapperUtil.toVille(villeDto, departement);
        List<Ville> villes = villeService.insertVille(ville);
        List<VilleDto> dtos = villes.stream().map(MapperUtil::toVilleDto).toList();

        return ResponseEntity.ok(dtos);
    }

    /**
     * Met à jour une ville identifiée par son nom.
     *
     * @param nom           nom actuel de la ville cible
     * @param villeDto      nouvelles données
     * @param bindingResult résultat de validation
     * @return Liste mise à jour des {@link VilleDto} ou erreurs
     */
    @PutMapping("/nom/{nom}")
    public ResponseEntity<?> updateVilleByNom(@PathVariable String nom,
                                              @Valid @RequestBody VilleDto villeDto,
                                              BindingResult bindingResult) {

        villeValidator.validate(villeDto, bindingResult);
        if (bindingResult.hasErrors()) {
            List<String> erreurs = bindingResult.getAllErrors()
                    .stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        Departement departement = null;

        // Vérifie code département en priorité
        if (villeDto.getCodeDpt() != null && !villeDto.getCodeDpt().isBlank()) {
            departement = departementRepository.findByCode(villeDto.getCodeDpt()).orElse(null);
            if (departement == null) {
                return ResponseEntity.badRequest().body("Code département introuvable : " + villeDto.getCodeDpt());
            }
        } else if (villeDto.getNomDepartement() != null && !villeDto.getNomDepartement().isBlank()) {
            departement = departementRepository.findByNom(villeDto.getNomDepartement()).orElse(null);
            if (departement == null) {
                return ResponseEntity.badRequest().body("Nom département introuvable : " + villeDto.getNomDepartement());
            }
        }

        Ville villeModifiee = MapperUtil.toVille(villeDto, departement);
        List<Ville> villes = villeService.modifierVilleParNom(nom, villeModifiee);
        List<VilleDto> dtos = villes.stream().map(MapperUtil::toVilleDto).toList();

        return ResponseEntity.ok(dtos);
    }

    /**
     * Met à jour une ville identifiée par son identifiant.
     *
     * @param id            identifiant de la ville cible
     * @param villeDto      nouvelles données
     * @param bindingResult résultat de validation
     * @return Liste mise à jour des {@link VilleDto} ou erreurs
     */
    @Operation(summary = "Met à jour une ville existante par son ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste mise à jour des villes",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class))),
            @ApiResponse(responseCode = "404", description = "Ville non trouvée",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateVille(@PathVariable Long id,
                                         @Valid @RequestBody VilleDto villeDto,
                                         BindingResult bindingResult) {

        villeValidator.validate(villeDto, bindingResult);
        if (bindingResult.hasErrors()) {
            List<String> erreurs = bindingResult.getAllErrors()
                    .stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        Departement departement = null;

        if (villeDto.getCodeDpt() != null && !villeDto.getCodeDpt().isBlank()) {
            departement = departementRepository.findByCode(villeDto.getCodeDpt()).orElse(null);
            if (departement == null) {
                return ResponseEntity.badRequest().body("Code département introuvable : " + villeDto.getCodeDpt());
            }
        } else if (villeDto.getNomDepartement() != null && !villeDto.getNomDepartement().isBlank()) {
            departement = departementRepository.findByNom(villeDto.getNomDepartement()).orElse(null);
            if (departement == null) {
                return ResponseEntity.badRequest().body("Nom département introuvable : " + villeDto.getNomDepartement());
            }
        }

        Ville villeModifiee = MapperUtil.toVille(villeDto, departement);
        List<Ville> villes = villeService.modifierVille(id, villeModifiee);
        List<VilleDto> dtos = villes.stream().map(MapperUtil::toVilleDto).toList();

        return ResponseEntity.ok(dtos);
    }

    /**
     * Supprime une ville par son nom.
     *
     * @param nom nom de la ville
     * @return Liste mise à jour des {@link VilleDto}
     */
    @DeleteMapping("/nom/{nom}")
    public ResponseEntity<List<VilleDto>> deleteVille(@PathVariable String nom) {
        List<Ville> villes = villeService.supprimerVilleParNom(nom);
        List<VilleDto> dtos = villes.stream().map(MapperUtil::toVilleDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Supprime une ville par son identifiant.
     *
     * @param id identifiant de la ville
     * @return Liste mise à jour des {@link VilleDto}
     */
    @Operation(summary = "Supprime une ville par son identifiant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste mise à jour des villes",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class))),
            @ApiResponse(responseCode = "404", description = "Ville non trouvée",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<List<VilleDto>> deleteVilleById(@PathVariable Long id) {
        List<Ville> villes = villeService.supprimerVille(id);
        List<VilleDto> dtos = villes.stream().map(MapperUtil::toVilleDto).toList();
        return ResponseEntity.ok(dtos);
    }

    @Override
    public List<Ville> insertVille(Ville ville) {
        return List.of();
    }

    @Override
    public List<Ville> modifierVille(Long idVille, Ville villeModifie) {
        return List.of();
    }

    @Override
    public List<Ville> modifierVilleParNom(String nom, Ville villeModifiee) {
        return List.of();
    }

    @Override
    public List<Ville> supprimerVille(Long idVille) {
        return List.of();
    }

    @Override
    public List<Ville> supprimerVilleParNom(String nom) {
        return List.of();
    }
}
