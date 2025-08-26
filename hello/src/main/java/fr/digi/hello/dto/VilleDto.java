package fr.digi.hello.dto;

/**
 * Data Transfer Object (DTO) représentant une {@link fr.digi.hello.items.Ville}.
 * <p>
 * Utilisé pour transférer les données liées à une ville entre différentes
 * couches de l'application (contrôleurs, services, etc.) sans exposer directement
 * l'entité JPA.
 * </p>
 */
public class VilleDto {

    /** Identifiant unique de la ville (optionnel selon le contexte de création). */
    private Integer id;

    /** Nom de la ville (ex. "Bordeaux"). */
    private String nom;

    /** Nombre d’habitants de la ville. */
    private Integer nbHabitants;

    /** Nom du département auquel la ville appartient (ex. "Gironde"). */
    private String nomDepartement;

    /** Code du département de la ville (ex. "33"). */
    private String codeDpt;

    /**
     * Constructeur par défaut requis pour la sérialisation/désérialisation JSON (Jackson).
     */
    public VilleDto() {}

    /**
     * Constructeur complet permettant l’initialisation de tous les champs.
     *
     * @param id             identifiant unique de la ville
     * @param nom            nom de la ville
     * @param nbHabitants    nombre d’habitants
     * @param nomDepartement nom du département d’appartenance
     * @param codeDpt        code du département associé
     */
    public VilleDto(Integer id, String nom, Integer nbHabitants,
                    String nomDepartement, String codeDpt) {
        this.id = id;
        this.nom = nom;
        this.nbHabitants = nbHabitants;
        this.nomDepartement = nomDepartement;
        this.codeDpt = codeDpt;
    }

    /**
     * @return identifiant unique de la ville
     */
    public Integer getId() {
        return id;
    }

    /**
     * Définit l’identifiant unique de la ville.
     *
     * @param id identifiant unique
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return nom de la ville
     */
    public String getNom() {
        return nom;
    }

    /**
     * Définit le nom de la ville.
     *
     * @param nom nom de la ville
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * @return nombre d’habitants de la ville
     */
    public Integer getNbHabitants() {
        return nbHabitants;
    }

    /**
     * Définit le nombre d’habitants de la ville.
     *
     * @param nbHabitants nombre d’habitants
     */
    public void setNbHabitants(Integer nbHabitants) {
        this.nbHabitants = nbHabitants;
    }

    /**
     * @return nom du département dont la ville dépend
     */
    public String getNomDepartement() {
        return nomDepartement;
    }

    /**
     * Définit le nom du département auquel appartient la ville.
     *
     * @param nomDepartement nom du département
     */
    public void setNomDepartement(String nomDepartement) {
        this.nomDepartement = nomDepartement;
    }

    /**
     * @return code du département associé
     */
    public String getCodeDpt() {
        return codeDpt;
    }

    /**
     * Définit le code du département associé.
     *
     * @param codeDpt code du département
     */
    public void setCodeDpt(String codeDpt) {
        this.codeDpt = codeDpt;
    }
}
