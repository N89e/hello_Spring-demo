package fr.digi.hello.services.impl;

import fr.digi.hello.items.Departement;
import fr.digi.hello.repository.DepartementRepository;
import fr.digi.hello.services.DepartementService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service gérant la logique métier liée aux {@link Departement}.
 * <p>
 * Fournit des opérations d'insertion, de modification et de suppression
 * des départements, avec accès à la base via {@link DepartementRepository}
 * et {@link EntityManager} pour certaines requêtes personnalisées.
 * </p>
 */
@Service
@Transactional
@Primary
public class DepartementServiceImpl implements DepartementService {

    @PersistenceContext
    private EntityManager entityManager;

    private final DepartementRepository departementRepository;

    /**
     * Constructeur avec injection du {@link DepartementRepository}.
     *
     * @param departementRepository repository d’accès aux départements
     */
    public DepartementServiceImpl(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    /**
     * Insère un nouveau département en base.
     *
     * @param departement département à insérer
     * @return liste complète des départements après insertion
     */
    @Override
    public List<Departement> insertDepartement(Departement departement) {
        departementRepository.save(departement);
        return departementRepository.findAll();
    }

    /**
     * Modifie un département existant identifié par son identifiant.
     * <p>
     * Si le département existe, ses attributs nom et code sont mis à jour.
     * </p>
     *
     * @param idDepartement  identifiant du département à modifier
     * @param departementModifie données modifiées
     * @return liste complète des départements après modification
     */
    @Override
    public List<Departement> modifierDepartement(Long idDepartement, Departement departementModifie) {
        Optional<Departement> opt = departementRepository.findById(idDepartement);
        if (opt.isPresent()) {
            Departement departement = opt.get();
            departement.setNom(departementModifie.getNom());
            departement.setCode(departementModifie.getCode());
            departementRepository.save(departement);
        }
        return departementRepository.findAll();
    }

    /**
     * Modifie un département existant identifié par son nom (insensible à la casse).
     * <p>
     * Sélectionne le premier département correspondant et met à jour ses attributs.
     * </p>
     *
     * @param nom            nom du département à modifier
     * @param departementModifie données modifiées
     * @return liste complète des départements après modification
     */
    @Override
    public List<Departement> modifierDepartementParNom(String nom, Departement departementModifie) {
        List<Departement> departements = entityManager.createQuery(
                        "SELECT d FROM Departement d WHERE LOWER(d.nom) = LOWER(:nom)", Departement.class)
                .setParameter("nom", nom)
                .getResultList();

        if (!departements.isEmpty()) {
            Departement departement = departements.get(0);
            departement.setNom(departementModifie.getNom());
            departement.setCode(departementModifie.getCode());
            entityManager.merge(departement);
        }

        return entityManager.createQuery("SELECT d FROM Departement d", Departement.class)
                .getResultList();
    }

    /**
     * Supprime un département identifié par son identifiant.
     *
     * @param idDepartement identifiant du département à supprimer
     * @return liste complète des départements après suppression
     */
    @Override
    public List<Departement> supprimerDepartement(Long idDepartement) {
        departementRepository.deleteById(idDepartement);
        return departementRepository.findAll();
    }

    /**
     * Supprime un département identifié par son nom.
     * <p>
     * La suppression est effectuée via l’{@link EntityManager} pour gérer la persistance.
     * </p>
     *
     * @param nom nom du département à supprimer
     * @return liste complète des départements après suppression
     */
    @Override
    public List<Departement> supprimerDepartementParNom(String nom) {
        Optional<Departement> opt = departementRepository.findByNom(nom);
        if (opt.isPresent()) {
            Departement departement = opt.get();

            if (entityManager.contains(departement)) {
                entityManager.remove(departement);
            } else {
                entityManager.remove(entityManager.merge(departement));
            }
        }
        return entityManager.createQuery("SELECT d FROM Departement d", Departement.class)
                .getResultList();
    }
}
