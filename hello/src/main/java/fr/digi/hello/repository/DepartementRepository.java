package fr.digi.hello.repository;

import fr.digi.hello.items.Departement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Interface de repository Spring Data JPA pour l’accès aux {@link Departement}.
 * <p>
 * Étend {@link JpaRepository} fournissant les opérations CRUD standards,
 * ainsi que des méthodes personnalisées pour rechercher un département
 * par son code unique ou par son nom.
 * </p>
 */
public interface DepartementRepository extends JpaRepository<Departement, Long> {

    /**
     * Recherche un département par son code unique.
     *
     * @param code code du département (ex. "33", "2A")
     * @return un {@link Optional} contenant le département s’il existe, sinon vide
     */
    Optional<Departement> findByCode(String code);

    /**
     * Recherche un département par son nom.
     *
     * @param nom nom du département (ex. "Gironde")
     * @return un {@link Optional} contenant le département s’il existe, sinon vide
     */
    Optional<Departement> findByNom(String nom);
}
