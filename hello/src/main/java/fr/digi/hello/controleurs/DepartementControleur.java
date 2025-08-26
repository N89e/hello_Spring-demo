package fr.digi.hello.controleurs;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import fr.digi.hello.dto.DepartementDto;
import fr.digi.hello.dto.VilleDto;
import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Ville;
import fr.digi.hello.mappers.MapperUtil;
import fr.digi.hello.items.Departement;
import fr.digi.hello.services.impl.DepartementServiceImpl;
import fr.digi.hello.services.impl.GetDepartementServiceImpl;
import fr.digi.hello.services.impl.GetVilleServiceImpl;
import fr.digi.hello.validators.DepartementValidator;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST permettant de gérer les opérations relatives aux {@link Departement}.
 * <p>
 * Expose des endpoints pour effectuer des opérations CRUD (Create, Read, Update, Delete),
 * ainsi que pour rechercher des départements et récupérer les villes associées.
 */
@RestController
@RequestMapping("/departements")
@Validated
public class DepartementControleur {

    private final GetVilleServiceImpl getVilleService;
    private final DepartementServiceImpl departementService;
    private final GetDepartementServiceImpl getDepartementService;
    private final DepartementValidator departementValidator;

    public DepartementControleur(GetVilleServiceImpl getVilleService,
                                 DepartementServiceImpl departementService,
                                 GetDepartementServiceImpl getDepartementService,
                                 DepartementValidator departementValidator) {
        this.getVilleService = getVilleService;
        this.departementService = departementService;
        this.getDepartementService = getDepartementService;
        this.departementValidator = departementValidator;
    }

    /**
     * Récupère la liste de tous les départements.
     *
     * @return Liste de {@link DepartementDto}
     * @throws FunctionalException en cas d'erreur de récupération
     */
    @GetMapping
    public List<DepartementDto> getAllDepartements() throws FunctionalException {
        return getDepartementService.extractDepartements().stream()
                .map(MapperUtil::toDepartementDto)
                .toList();
    }

    /**
     * Récupère un département par son identifiant unique.
     *
     * @param id Identifiant du département (positif)
     * @return {@link DepartementDto} correspondant
     * @throws FunctionalException si le département est introuvable
     */
    @GetMapping("/{id}")
    public ResponseEntity<DepartementDto> getDepartementById(@PathVariable @Positive Long id) throws FunctionalException {
        Departement departement = getDepartementService.extractDepartement(id)
                .orElseThrow(() -> new FunctionalException("Département non trouvé avec id: " + id));
        return ResponseEntity.ok(MapperUtil.toDepartementDto(departement));
    }

    /**
     * Récupère un département par son nom.
     *
     * @param nom Nom du département
     * @return {@link DepartementDto} correspondant
     * @throws FunctionalException si le département est introuvable
     */
    @GetMapping("/nom/{nom}")
    public ResponseEntity<DepartementDto> getDepartementByNom(@PathVariable String nom) throws FunctionalException {
        Departement departement = getDepartementService.extractDepartement(nom)
                .orElseThrow(() -> new FunctionalException("Département non trouvé avec nom: " + nom));
        return ResponseEntity.ok(MapperUtil.toDepartementDto(departement));
    }

    /**
     * Exporte au format PDF les informations d'un département spécifié par son code.
     *
     * <p>Le PDF contient :</p>
     * <ul>
     *     <li>Le code du département</li>
     *     <li>Le nom du département</li>
     *     <li>Une table listant les villes du département avec leur nom et leur population</li>
     * </ul>
     *
     * <p>Le fichier PDF est envoyé directement en réponse HTTP, avec un header
     * Content-Disposition pour forcer le téléchargement.</p>
     *
     * @param code Code du département à exporter
     * @param response HttpServletResponse pour écrire le flux PDF en sortie
     * @throws FunctionalException si le département identifié par le code n'existe pas
     * @throws Exception pour toutes autres erreurs lors de la génération du PDF
     */
    @GetMapping("/export/pdf/{code}")
    public void exportDepartementPdf(@PathVariable String code, HttpServletResponse response) throws Exception {
        Departement departement = getDepartementService.findByCode(code)
                .orElseThrow(() -> new FunctionalException("departement.notfound"));

        List<Ville> villes = departement.getVilles(); // ou charger via service si relation bidirectionnelle instanciée

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=departement_" + code + ".pdf");

        PdfWriter writer = new PdfWriter(response.getOutputStream());
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);
        PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

        document.add(new Paragraph("Détails du département")
                .setBold().setFontSize(16).setMarginBottom(10));

        document.add(new Paragraph("Code : " + departement.getCode()));
        document.add(new Paragraph("Nom : " + departement.getNom()).setMarginBottom(15));

        Table table = new Table(new float[]{4, 2});
        table.addHeaderCell(new Cell()
                .add(new Paragraph("Nom de la ville").setFont(fontBold))
                .setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell()
                .add(new Paragraph("Population").setFont(fontBold))
                .setTextAlignment(TextAlignment.CENTER));

        for (Ville ville : villes) {
            table.addCell(new Cell().add(new Paragraph(ville.getNom())));
            table.addCell(new Cell().add(new Paragraph(String.valueOf(ville.getNbHabitants()))));
        }


        document.add(table);

        document.close();
        response.flushBuffer();
    }

    /**
     * Récupère les N plus grandes villes d'un département.
     *
     * @param code Code du département
     * @param n    Nombre de villes à récupérer (par défaut 3)
     * @return Liste de {@link VilleDto}
     * @throws FunctionalException si aucune ville correspondante n'est trouvée
     */
    @GetMapping("/{code}/plus-grandes")
    public ResponseEntity<List<VilleDto>> getNPlusGrandesVilles(@PathVariable Long code,
                                                                @RequestParam(defaultValue = "3") int n) throws FunctionalException {
        List<VilleDto> villes = getVilleService.findByDepartementAndPopulationGreaterThan(code.toString(), n)
                .stream().map(MapperUtil::toVilleDto).toList();
        if (villes.isEmpty()) {
            throw new FunctionalException("Aucune ville trouvée avec population > " + n);
        }
        return ResponseEntity.ok(villes);
    }

    /**
     * Récupère les villes d'un département dont la population est comprise entre deux bornes.
     *
     * @param code Code du département
     * @param min  Population minimale
     * @param max  Population maximale
     * @return Liste de {@link VilleDto}
     * @throws FunctionalException si aucune ville n'est trouvée dans cet intervalle
     */
    @GetMapping("/{code}/par-population")
    public ResponseEntity<List<VilleDto>> getVillesParPopulation(@PathVariable Long code,
                                                                 @RequestParam int min,
                                                                 @RequestParam int max) throws FunctionalException {
        List<VilleDto> villes = getVilleService.findByDepartementAndPopulationBetween(code.toString(), min, max)
                .stream().map(MapperUtil::toVilleDto).toList();
        if (villes.isEmpty()) {
            throw new FunctionalException("Aucune ville trouvée avec population comprise entre " + min + " et " + max);
        }
        return ResponseEntity.ok(villes);
    }

    /**
     * Crée un nouveau département.
     *
     * @param departementDto DTO du département à créer
     * @param bindingResult  Résultats de validation
     * @return Liste de {@link DepartementDto} mise à jour
     * @throws FunctionalException en cas d'erreur logique
     */
    @PostMapping
    public ResponseEntity<?> createDepartement(@RequestBody DepartementDto departementDto,
                                               BindingResult bindingResult) throws FunctionalException {
        departementValidator.validate(departementDto, bindingResult);

        if (getDepartementService.findByCode(departementDto.getCode()).isPresent()) {
            bindingResult.rejectValue("code", "CodeDptExiste", "Un département avec ce code existe déjà");
        }

        if (bindingResult.hasErrors()) {
            List<String> erreurs = bindingResult.getAllErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        if (getDepartementService.extractDepartement(departementDto.getNom()).isPresent()) {
            return ResponseEntity.badRequest().body("Un département avec ce nom existe déjà");
        }

        Departement departement = MapperUtil.toDepartement(departementDto);
        List<Departement> departements = departementService.insertDepartement(departement);
        List<DepartementDto> dtos = departements.stream().map(MapperUtil::toDepartementDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Met à jour un département existant identifié par son nom.
     *
     * @param nom            Nom du département cible
     * @param departementDto Nouvelles informations du département
     * @param bindingResult  Résultats de validation
     * @return Liste de {@link DepartementDto} mise à jour
     * @throws FunctionalException en cas d'erreur
     */
    @PutMapping("/nom/{nom}")
    public ResponseEntity<?> updateDepartementNom(@PathVariable String nom,
                                                  @RequestBody DepartementDto departementDto,
                                                  BindingResult bindingResult) throws FunctionalException {
        departementValidator.validate(departementDto, bindingResult);
        if (bindingResult.hasErrors()) {
            List<String> erreurs = bindingResult.getAllErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        if (getDepartementService.extractDepartement(nom).isEmpty()) {
            return ResponseEntity.badRequest().body("Le département à modifier n'existe pas");
        }

        if (!nom.equals(departementDto.getNom()) &&
                getDepartementService.extractDepartement(departementDto.getNom()).isPresent()) {
            return ResponseEntity.badRequest().body("Un département avec ce nom existe déjà");
        }

        Departement departement = MapperUtil.toDepartement(departementDto);
        List<Departement> departements = departementService.modifierDepartementParNom(nom, departement);
        List<DepartementDto> dtos = departements.stream().map(MapperUtil::toDepartementDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Met à jour un département existant identifié par son id.
     *
     * @param id             Identifiant du département
     * @param departementDto Données mises à jour
     * @param bindingResult  Résultats de validation
     * @return Liste mise à jour de {@link DepartementDto}
     * @throws FunctionalException si une condition métier n'est pas respectée
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDepartement(@PathVariable @Positive Long id,
                                               @RequestBody DepartementDto departementDto,
                                               BindingResult bindingResult) throws FunctionalException {
        departementValidator.validate(departementDto, bindingResult);
        if (bindingResult.hasErrors()) {
            List<String> erreurs = bindingResult.getAllErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .toList();
            return ResponseEntity.badRequest().body(erreurs);
        }

        if (getDepartementService.extractDepartement(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (getDepartementService.extractDepartement(departementDto.getNom()).isPresent()) {
            return ResponseEntity.badRequest().body("Un département avec ce nom existe déjà");
        }

        Departement departement = MapperUtil.toDepartement(departementDto);
        List<Departement> departements = departementService.modifierDepartement(id, departement);
        List<DepartementDto> dtos = departements.stream().map(MapperUtil::toDepartementDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Supprime un département en fonction de son identifiant.
     *
     * @param id Identifiant du département
     * @return Liste mise à jour de {@link DepartementDto}
     * @throws FunctionalException si le département n'existe pas
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDepartement(@PathVariable @Positive Long id) throws FunctionalException {
        if (getDepartementService.extractDepartement(id).isEmpty()) {
            return ResponseEntity.badRequest().body("Le département à supprimer n'existe pas !");
        }

        List<Departement> departements = departementService.supprimerDepartement(id);
        List<DepartementDto> dtos = departements.stream().map(MapperUtil::toDepartementDto).toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Supprime un département en fonction de son nom.
     *
     * @param nom Nom du département
     * @return Liste mise à jour de {@link DepartementDto}
     * @throws FunctionalException si le département n'existe pas
     */
    @DeleteMapping("/nom/{nom}")
    public ResponseEntity<?> deleteDepartementParNom(@PathVariable String nom) throws FunctionalException {
        if (getDepartementService.extractDepartement(nom).isEmpty()) {
            return ResponseEntity.badRequest().body("Le département à supprimer n'existe pas !");
        }

        List<Departement> departements = departementService.supprimerDepartementParNom(nom);
        List<DepartementDto> dtos = departements.stream().map(MapperUtil::toDepartementDto).toList();
        return ResponseEntity.ok(dtos);
    }
}
