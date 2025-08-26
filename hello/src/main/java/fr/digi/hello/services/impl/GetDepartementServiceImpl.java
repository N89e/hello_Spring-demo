package fr.digi.hello.services.impl;

import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Departement;
import fr.digi.hello.repository.DepartementRepository;
import fr.digi.hello.services.GetDepartementService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Primary;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Service dédié à la récupération (lecture) des données des {@link Departement}.
 * <p>
 * Fournit des méthodes pour extraire un ou plusieurs départements à partir de leur
 * code, identifiant ou nom, en encapsulant les sérialisations d’exceptions métier via {@link FunctionalException}.
 * </p>
 */
@Service
@Primary
public class GetDepartementServiceImpl implements GetDepartementService {

    @PersistenceContext
    private EntityManager entityManager;

    private final DepartementRepository departementRepository;
    private final MessageSource messageSource;

    /**
     * Constructeur avec injection du {@link DepartementRepository}.
     *
     * @param departementRepository repository utilisé pour les accès aux départements
     */
    public GetDepartementServiceImpl(DepartementRepository departementRepository, MessageSource messageSource) {
        this.departementRepository = departementRepository;
        this.messageSource = messageSource;
    }

    /**
     * Recherche un département par son code unique.
     *
     * @param code code du département (ex. "33")
     * @return un {@link Optional} contenant le département si trouvé, sinon vide
     */
    @Override
    public Optional<Departement> findByCode(String code) throws FunctionalException {
        Optional<Departement> dpt = departementRepository.findByCode(code);
        if (dpt.isEmpty()) {
            Locale locale = LocaleContextHolder.getLocale();
            String msg = messageSource.getMessage("departement.notfound", new Object[]{code}, locale);
            throw new FunctionalException(msg);
        }
        return dpt;
    }

    /**
     * Extrait la liste complète des départements.
     *
     * @return liste non vide des départements
     * @throws FunctionalException si aucun département n’est trouvé
     */
    @Override
    public List<Departement> extractDepartements() throws FunctionalException {
        List<Departement> dpt = entityManager.createQuery("SELECT d FROM Departement d", Departement.class)
                .getResultList();
        if (dpt.isEmpty()) {
            throw new FunctionalException("Aucun département trouvé !");
        }
        return dpt;
    }

    /**
     * Extrait un département à partir de son identifiant unique.
     *
     * @param id identifiant du département
     * @return département si trouvé encapsulé dans {@link Optional}
     * @throws FunctionalException si aucun département n’est trouvé avec cet identifiant
     */
    @Override
    public Optional<Departement> extractDepartement(Long id) throws FunctionalException {
        Optional<Departement> dpt = departementRepository.findById(id);
        if (dpt.isEmpty()) {
            throw new FunctionalException("Aucun département trouvé !");
        }
        return dpt;
    }

    /**
     * Extrait un département à partir de son nom (recherche insensible à la casse).
     *
     * @param nom nom du département
     * @return département si trouvé encapsulé dans {@link Optional}
     * @throws FunctionalException si aucun département n’est trouvé avec ce nom
     */
    @Override
    public Optional<Departement> extractDepartement(String nom) throws FunctionalException {
        List<Departement> dpt = entityManager.createQuery(
                        "SELECT d FROM Departement d WHERE LOWER(d.nom) = LOWER(:nom)", Departement.class)
                .setParameter("nom", nom)
                .getResultList();
        if (dpt.isEmpty()) {
            throw new FunctionalException("Aucun département trouvé !");
        }
        return dpt.stream().findFirst();
    }
}
