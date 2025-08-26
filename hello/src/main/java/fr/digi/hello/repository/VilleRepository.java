package fr.digi.hello.repository;

import fr.digi.hello.items.Departement;
import fr.digi.hello.items.Ville;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Interface de repository Spring Data JPA pour l’accès aux {@link Ville}.
 * <p>
 * Fournit les opérations CRUD classiques via {@link JpaRepository}, ainsi que
 * des méthodes spécifiques pour rechercher des villes par nom, population, ou département.
 * </p>
 */
public interface VilleRepository extends JpaRepository<Ville, Long> {

    /**
     * Recherche la liste des villes dont le nom correspond exactement à celui donné.
     *
     * @param nom nom exact de la ville
     * @return liste des villes correspondantes (peut être vide)
     */
    List<Ville> findByNom(String nom);

    /**
     * Recherche la liste des villes dont le nom commence par le préfixe donné.
     *
     * @param prefix préfixe du nom recherché
     * @return liste des villes correspondantes
     */
    List<Ville> findByNomStartingWith(String prefix);

    /**
     * Recherche les villes dont la population est strictement supérieure à une valeur donnée,
     * triées par nombre d’habitants décroissant.
     *
     * @param min population minimale (exclue)
     * @return liste des villes correspondantes
     */
    List<Ville> findByNbHabitantsGreaterThanOrderByNbHabitantsDesc(int min);

    /**
     * Recherche les villes dont la population est comprise dans un intervalle,
     * triées par nombre d’habitants décroissant.
     *
     * @param min borne inférieure (incluse)
     * @param max borne supérieure (incluse)
     * @return liste des villes correspondantes
     */
    List<Ville> findByNbHabitantsBetweenOrderByNbHabitantsDesc(int min, int max);

    /**
     * Recherche les villes appartenant à un département donné et dont la population
     * est strictement supérieure à un minimum, triées par population décroissante.
     *
     * @param departement le département cible
     * @param min         population minimale (exclue)
     * @return liste des villes correspondantes
     */
    List<Ville> findByDepartementAndNbHabitantsGreaterThanOrderByNbHabitantsDesc(Departement departement, int min);

    /**
     * Recherche les villes d’un département donné dont la population est comprise dans un intervalle,
     * triées par population décroissante.
     *
     * @param departement département cible
     * @param min         borne minimale (incluse)
     * @param max         borne maximale (incluse)
     * @return liste des villes correspondantes
     */
    List<Ville> findByDepartementAndNbHabitantsBetweenOrderByNbHabitantsDesc(Departement departement, int min, int max);

    /**
     * Recherche les N premières villes les plus peuplées d’un département donné,
     * triées par nombre d’habitants décroissant.
     * <p>
     * L’argument {@link Pageable} permet de spécifier la limite (nombre de villes retournées).
     * </p>
     *
     * @param departement département cible
     * @param pageable    objet Pageable avec la limite N
     * @return liste des villes triées par population décroissante
     */
    @Query("SELECT v FROM Ville v WHERE v.departement = :departement ORDER BY v.nbHabitants DESC")
    List<Ville> findTopNVillesByDepartementOrderByNbHabitantsDesc(@Param("departement") Departement departement, Pageable pageable);
}
