package fr.digi.hello.generiqueData;

import fr.digi.hello.items.Departement;
import fr.digi.hello.items.Ville;
import fr.digi.hello.repository.DepartementRepository;
import fr.digi.hello.repository.VilleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Composant Spring qui charge initialement les données des villes à partir d’un fichier CSV.
 * <p>
 * Cette classe implémente {@link CommandLineRunner} pour exécuter la méthode {@link #run(String...)}
 * automatiquement au démarrage de l’application.
 * <p>
 * Le chargement des villes s’effectue uniquement si la table correspondante est vide,
 * afin d’éviter les doublons en cas de redémarrage de l’application.
 * <p>
 * Le fichier CSV doit être présent dans le classpath sous /src/main/resources avec le nom {@code villes.csv}.
 * Le CSV doit contenir au minimum les colonnes suivantes séparées par des points-virgules :
 * nom;population;codeDépartement (au moins 4 colonnes selon ce code d’extraction).
 * <p>
 * Chaque ligne est lue, validée, et la ville est liée à un département existant (via le code département).
 * Toute erreur (format invalide, département introuvable) est loguée à la console pour information.
 * </p>
 */
@Component
@Order(2)
@Profile("test")
public class VilleDataLoader implements CommandLineRunner {

    private final VilleRepository villeRepository;
    private final DepartementRepository departementRepository;

    /**
     * Constructeur avec injection des repositories nécessaires.
     *
     * @param villeRepository       repository d’accès aux villes
     * @param departementRepository repository d’accès aux départements
     */
    public VilleDataLoader(VilleRepository villeRepository, DepartementRepository departementRepository) {
        this.villeRepository = villeRepository;
        this.departementRepository = departementRepository;
    }

    /**
     * Charge les données des villes depuis un fichier CSV lors du démarrage.
     *
     * @param args arguments passés au démarrage (non utilisés)
     * @throws Exception en cas de problème lors de la lecture ou de l’insertion
     */
    @Override
    public void run(String... args) throws Exception {
        // Ne rien faire si des villes existent déjà en base
        if (villeRepository.count() > 0) {
            return;
        }

        // Chargement du fichier CSV depuis le classpath
        try (InputStream is = getClass().getResourceAsStream("/villes.csv")) {
            if (is == null) {
                throw new RuntimeException("Fichier villes.csv introuvable dans src/main/resources");
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line = br.readLine(); // lecture de l'en-tête, ignorée

                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(";");

                    if (parts.length < 4) {
                        System.out.println("Ligne ignorée (format invalide) : " + line);
                        continue;
                    }

                    String codeDept = parts[3].trim();
                    String nbHabitantsStr = parts[2].trim();
                    String nom = parts[1].trim();

                    if (nom.isEmpty()) {
                        System.out.println("Ville sans nom ignorée : " + line);
                        continue;
                    }

                    int nbHabitants = 0;
                    try {
                        nbHabitants = Integer.parseInt(nbHabitantsStr);
                    } catch (NumberFormatException e) {
                        System.out.println("Population invalide pour la ville " + nom + ", valeur : " + nbHabitantsStr + ". Mise à 0 par défaut.");
                    }

                    Departement dept = departementRepository.findByCode(codeDept)
                            .orElseThrow(() -> new RuntimeException("Département code '" + codeDept + "' introuvable pour ville " + nom));

                    Ville ville = new Ville(null, nom, nbHabitants, dept);
                    villeRepository.save(ville);
                }
            }
        }
    }
}
