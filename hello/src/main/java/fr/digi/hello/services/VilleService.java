package fr.digi.hello.services;

import fr.digi.hello.items.Ville;
import fr.digi.hello.repository.VilleRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.List;
import java.util.Optional;

/**
 * Service métier pour la gestion des {@link Ville}.
 * <p>
 * Fournit des opérations CRUD ainsi que des méthodes pour modifier ou supprimer
 * les villes en se basant sur leur identifiant ou leur nom.
 * </p>
 */
@Service
@Transactional
public class VilleService {

    private final VilleRepository villeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Constructeur avec injection du repository de ville.
     *
     * @param villeRepository repository pour l’accès aux données des villes
     */
    public VilleService(VilleRepository villeRepository) {
        this.villeRepository = villeRepository;
    }

    /**
     * Insère une nouvelle ville en base.
     *
     * @param ville ville à sauvegarder
     * @return liste complète des villes après insertion
     */
    @Operation(summary = "Crée une nouvelle ville")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste mise à jour des villes",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content)
    })
    public List<Ville> insertVille(Ville ville) {
        villeRepository.save(ville);
        return villeRepository.findAll();
    }

    /**
     * Met à jour une ville existante identifiée par son identifiant.
     * <p>
     * Met à jour le nom, la population et le département si fournis.
     * </p>
     *
     * @param idVille     identifiant de la ville à modifier
     * @param villeModifie données modifiées à appliquer
     * @return liste complète des villes après modification
     */
    @Operation(summary = "Met à jour une ville existante par son ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste mise à jour des villes",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class))),
            @ApiResponse(responseCode = "404", description = "Ville non trouvée",
                    content = @Content)
    })
    public List<Ville> modifierVille(Long idVille, Ville villeModifie) {
        Optional<Ville> opt = villeRepository.findById(idVille);
        if (opt.isPresent()) {
            Ville ville = opt.get();
            ville.setNom(villeModifie.getNom().toLowerCase());
            ville.setNbHabitants(villeModifie.getNbHabitants());

            if (villeModifie.getDepartement() != null) {
                ville.setDepartement(villeModifie.getDepartement());
            }

            villeRepository.save(ville);
        }
        return villeRepository.findAll();
    }

    /**
     * Met à jour une ville identifiée par son nom (insensible à la casse).
     * <p>
     * Met à jour nom, nombre d’habitants et département si les valeurs sont fournies.
     * </p>
     *
     * @param nom            nom actuel de la ville
     * @param villeModifiee données modifiées à appliquer
     * @return liste complète des villes après modification
     */
    public List<Ville> modifierVilleParNom(String nom, Ville villeModifiee) {
        List<Ville> villes = entityManager.createQuery(
                        "SELECT v FROM Ville v WHERE LOWER(v.nom) = LOWER(:nom)", Ville.class)
                .setParameter("nom", nom)
                .getResultList();

        if (!villes.isEmpty()) {
            Ville ville = villes.get(0);

            if (villeModifiee.getNom() != null && !villeModifiee.getNom().isBlank()) {
                ville.setNom(villeModifiee.getNom());
            }
            if (villeModifiee.getNbHabitants() != null && villeModifiee.getNbHabitants() > 0) {
                ville.setNbHabitants(villeModifiee.getNbHabitants());
            }
            if (villeModifiee.getDepartement() != null) {
                ville.setDepartement(villeModifiee.getDepartement());
            }

            entityManager.merge(ville);
        }

        return entityManager.createQuery("SELECT v FROM Ville v", Ville.class)
                .getResultList();
    }

    /**
     * Supprime une ville identifiée par son identifiant.
     *
     * @param idVille identifiant de la ville à supprimer
     * @return liste complète des villes après suppression
     */

    @Operation(summary = "Supprime une ville par son identifiant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste mise à jour des villes",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Ville.class))),
            @ApiResponse(responseCode = "404", description = "Ville non trouvée",
                    content = @Content)
    })
    public List<Ville> supprimerVille(Long idVille) {
        villeRepository.deleteById(idVille);
        return villeRepository.findAll();
    }

    /**
     * Supprime une ville identifiée par son nom (insensible à la casse).
     *
     * @param nom nom de la ville à supprimer
     * @return liste complète des villes après suppression
     */
    public List<Ville> supprimerVilleParNom(String nom) {
        Optional<Ville> opt = villeRepository.findByNom(nom).stream().findFirst();
        if (opt.isPresent()) {
            List<Ville> villes = entityManager.createQuery(
                            "SELECT v FROM Ville v WHERE LOWER(v.nom) = LOWER(:nom)", Ville.class)
                    .setParameter("nom", nom)
                    .getResultList();
            Ville ville = villes.get(0);
            entityManager.remove(ville);
        }
        return entityManager.createQuery("SELECT v FROM Ville v", Ville.class)
                .getResultList();
    }
}
