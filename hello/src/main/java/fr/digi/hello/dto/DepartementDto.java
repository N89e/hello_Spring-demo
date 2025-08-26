package fr.digi.hello.dto;

/**
 * Data Transfer Object (DTO) représentant un {@link fr.digi.hello.items.Departement}.
 * <p>
 * Ce DTO est utilisé pour transférer les données des départements entre
 * les différentes couches de l'application (contrôleurs, services, etc.),
 * sans exposer directement les entités JPA.
 * </p>
 */
public class DepartementDto {

    /** Identifiant unique du département (optionnel selon les cas d’utilisation). */
    private Integer id;

    /** Nom du département (ex. "Gironde"). */
    private String nom;

    /** Code du département (ex. "33"). */
    private String code;

    /**
     * Constructeur par défaut, requis notamment pour la sérialisation et
     * désérialisation JSON via Jackson.
     */
    public DepartementDto() {}

    /**
     * Constructeur complet permettant l’initialisation des principaux attributs.
     *
     * @param id   identifiant unique du département
     * @param nom  nom du département
     * @param code code du département
     */
    public DepartementDto(Integer id, String nom, String code) {
        this.id = id;
        this.nom = nom;
        this.code = code;
    }

    /**
     * @return identifiant unique du département
     */
    public Integer getId() {
        return id;
    }

    /**
     * Définit l’identifiant du département.
     *
     * @param id identifiant unique
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return nom du département
     */
    public String getNom() {
        return nom;
    }

    /**
     * Définit le nom du département.
     *
     * @param nom nom à associer
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * @return code du département
     */
    public String getCode() {
        return code;
    }

    /**
     * Définit le code du département.
     *
     * @param code code à attribuer
     */
    public void setCode(String code) {
        this.code = code;
    }
}
