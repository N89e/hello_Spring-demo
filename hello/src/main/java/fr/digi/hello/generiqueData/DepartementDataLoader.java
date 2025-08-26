package fr.digi.hello.generiqueData;

import fr.digi.hello.items.Departement;
import fr.digi.hello.repository.DepartementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Composant Spring chargé d'insérer les données initiales des {@link Departement}
 * dans la base de données au démarrage de l'application.
 * <p>
 * - Cette classe implémente {@link CommandLineRunner}, ce qui permet d'exécuter
 *   la méthode {@link #run(String...)} automatiquement après le lancement de
 *   l'application Spring Boot.
 * - L'annotation {@link Order} permet de définir la priorité d’exécution dans
 *   le cas où plusieurs loaders (ou runners) sont présents.
 * - Les données ne sont insérées que si la table est vide (test via {@code count()}),
 *   afin d'éviter les duplications.
 * </p>
 */
@Component
@Order(1)
@Profile("test")
public class DepartementDataLoader implements CommandLineRunner {

    private final DepartementRepository departementRepository;

    /**
     * Constructeur avec injection du repository de département.
     *
     * @param departementRepository DAO pour accéder et insérer les départements
     */
    public DepartementDataLoader(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    /**
     * Méthode exécutée automatiquement au démarrage de l'application.
     * <p>
     * Elle insère la liste des départements français (y compris l’outre-mer)
     * uniquement si aucun département n'est encore présent dans la base.
     * </p>
     *
     * @param args arguments potentiels passés en ligne de commande (non utilisés ici)
     * @throws Exception en cas de problème lors de l’insertion en base
     */
    @Override
    public void run(String... args) throws Exception {
        if (departementRepository.count() == 0) {
            departementRepository.save(new Departement(null, "Ain", "01"));
            departementRepository.save(new Departement(null, "Aisne", "02"));
            departementRepository.save(new Departement(null, "Allier", "03"));
            departementRepository.save(new Departement(null, "Alpes-de-Haute-Provence", "04"));
            departementRepository.save(new Departement(null, "Hautes-Alpes", "05"));
            departementRepository.save(new Departement(null, "Alpes-Maritimes", "06"));
            departementRepository.save(new Departement(null, "Ardèche", "07"));
            departementRepository.save(new Departement(null, "Ardennes", "08"));
            departementRepository.save(new Departement(null, "Ariège", "09"));
            departementRepository.save(new Departement(null, "Aube", "10"));
            departementRepository.save(new Departement(null, "Aude", "11"));
            departementRepository.save(new Departement(null, "Aveyron", "12"));
            departementRepository.save(new Departement(null, "Bouches-du-Rhône", "13"));
            departementRepository.save(new Departement(null, "Calvados", "14"));
            departementRepository.save(new Departement(null, "Cantal", "15"));
            departementRepository.save(new Departement(null, "Charente", "16"));
            departementRepository.save(new Departement(null, "Charente-Maritime", "17"));
            departementRepository.save(new Departement(null, "Cher", "18"));
            departementRepository.save(new Departement(null, "Corrèze", "19"));
            departementRepository.save(new Departement(null, "Corse-du-Sud", "2A"));
            departementRepository.save(new Departement(null, "Haute-Corse", "2B"));
            departementRepository.save(new Departement(null, "Côte-d'Or", "21"));
            departementRepository.save(new Departement(null, "Côtes-d'Armor", "22"));
            departementRepository.save(new Departement(null, "Creuse", "23"));
            departementRepository.save(new Departement(null, "Dordogne", "24"));
            departementRepository.save(new Departement(null, "Doubs", "25"));
            departementRepository.save(new Departement(null, "Drôme", "26"));
            departementRepository.save(new Departement(null, "Eure", "27"));
            departementRepository.save(new Departement(null, "Eure-et-Loir", "28"));
            departementRepository.save(new Departement(null, "Finistère", "29"));
            departementRepository.save(new Departement(null, "Gard", "30"));
            departementRepository.save(new Departement(null, "Haute-Garonne", "31"));
            departementRepository.save(new Departement(null, "Gers", "32"));
            departementRepository.save(new Departement(null, "Gironde", "33"));
            departementRepository.save(new Departement(null, "Hérault", "34"));
            departementRepository.save(new Departement(null, "Ille-et-Vilaine", "35"));
            departementRepository.save(new Departement(null, "Indre", "36"));
            departementRepository.save(new Departement(null, "Indre-et-Loire", "37"));
            departementRepository.save(new Departement(null, "Isère", "38"));
            departementRepository.save(new Departement(null, "Jura", "39"));
            departementRepository.save(new Departement(null, "Landes", "40"));
            departementRepository.save(new Departement(null, "Loir-et-Cher", "41"));
            departementRepository.save(new Departement(null, "Loire", "42"));
            departementRepository.save(new Departement(null, "Haute-Loire", "43"));
            departementRepository.save(new Departement(null, "Loire-Atlantique", "44"));
            departementRepository.save(new Departement(null, "Loiret", "45"));
            departementRepository.save(new Departement(null, "Lot", "46"));
            departementRepository.save(new Departement(null, "Lot-et-Garonne", "47"));
            departementRepository.save(new Departement(null, "Lozère", "48"));
            departementRepository.save(new Departement(null, "Maine-et-Loire", "49"));
            departementRepository.save(new Departement(null, "Manche", "50"));
            departementRepository.save(new Departement(null, "Marne", "51"));
            departementRepository.save(new Departement(null, "Haute-Marne", "52"));
            departementRepository.save(new Departement(null, "Mayenne", "53"));
            departementRepository.save(new Departement(null, "Meurthe-et-Moselle", "54"));
            departementRepository.save(new Departement(null, "Meuse", "55"));
            departementRepository.save(new Departement(null, "Morbihan", "56"));
            departementRepository.save(new Departement(null, "Moselle", "57"));
            departementRepository.save(new Departement(null, "Nièvre", "58"));
            departementRepository.save(new Departement(null, "Nord", "59"));
            departementRepository.save(new Departement(null, "Oise", "60"));
            departementRepository.save(new Departement(null, "Orne", "61"));
            departementRepository.save(new Departement(null, "Pas-de-Calais", "62"));
            departementRepository.save(new Departement(null, "Puy-de-Dôme", "63"));
            departementRepository.save(new Departement(null, "Pyrénées-Atlantiques", "64"));
            departementRepository.save(new Departement(null, "Hautes-Pyrénées", "65"));
            departementRepository.save(new Departement(null, "Pyrénées-Orientales", "66"));
            departementRepository.save(new Departement(null, "Bas-Rhin", "67"));
            departementRepository.save(new Departement(null, "Haut-Rhin", "68"));
            departementRepository.save(new Departement(null, "Rhône", "69"));
            departementRepository.save(new Departement(null, "Haute-Saône", "70"));
            departementRepository.save(new Departement(null, "Saône-et-Loire", "71"));
            departementRepository.save(new Departement(null, "Sarthe", "72"));
            departementRepository.save(new Departement(null, "Savoie", "73"));
            departementRepository.save(new Departement(null, "Haute-Savoie", "74"));
            departementRepository.save(new Departement(null, "Paris", "75"));
            departementRepository.save(new Departement(null, "Seine-Maritime", "76"));
            departementRepository.save(new Departement(null, "Seine-et-Marne", "77"));
            departementRepository.save(new Departement(null, "Yvelines", "78"));
            departementRepository.save(new Departement(null, "Deux-Sèvres", "79"));
            departementRepository.save(new Departement(null, "Somme", "80"));
            departementRepository.save(new Departement(null, "Tarn", "81"));
            departementRepository.save(new Departement(null, "Tarn-et-Garonne", "82"));
            departementRepository.save(new Departement(null, "Var", "83"));
            departementRepository.save(new Departement(null, "Vaucluse", "84"));
            departementRepository.save(new Departement(null, "Vendée", "85"));
            departementRepository.save(new Departement(null, "Vienne", "86"));
            departementRepository.save(new Departement(null, "Haute-Vienne", "87"));
            departementRepository.save(new Departement(null, "Vosges", "88"));
            departementRepository.save(new Departement(null, "Yonne", "89"));
            departementRepository.save(new Departement(null, "Territoire de Belfort", "90"));
            departementRepository.save(new Departement(null, "Essonne", "91"));
            departementRepository.save(new Departement(null, "Hauts-de-Seine", "92"));
            departementRepository.save(new Departement(null, "Seine-Saint-Denis", "93"));
            departementRepository.save(new Departement(null, "Val-de-Marne", "94"));
            departementRepository.save(new Departement(null, "Val-d'Oise", "95"));
            departementRepository.save(new Departement(null, "Guadeloupe", "971"));
            departementRepository.save(new Departement(null, "Martinique", "972"));
            departementRepository.save(new Departement(null, "Guyane", "973"));
            departementRepository.save(new Departement(null, "La Réunion", "974"));
            departementRepository.save(new Departement(null, "Mayotte", "976"));
        }
    }
}
