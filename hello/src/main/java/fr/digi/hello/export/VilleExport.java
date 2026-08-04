package fr.digi.hello.export;

import fr.digi.hello.exceptionPersonal.FunctionalException;
import fr.digi.hello.items.Ville;
import fr.digi.hello.services.GetVilleService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Component
public class VilleExport {

    private final GetVilleService getVilleService;

    public VilleExport(GetVilleService getVilleService){
        this.getVilleService = getVilleService;
    }

    /**
     * Export CSV des villes avec population strictement supérieure à une valeur minimale.
     *
     * <p>La méthode génère un fichier CSV nommé
     * "villes_population_min_{min}.csv" contenant les colonnes :</p>
     * <ul>
     *   <li>Nom</li>
     *   <li>Population</li>
     *   <li>Code Département</li>
     *   <li>Nom Département</li>
     * </ul>
     *
     * <p>Le fichier est envoyé en réponse HTTP en tant que pièce jointe à télécharger.</p>
     *
     * @param min Population minimale (exclue) des villes à exporter
     * @param response HttpServletResponse utilisé pour écrire le fichier CSV en sortie
     * @throws FunctionalException si aucune ville ne correspond au critère
     * @throws IOException en cas d'erreur lors de l'écriture de la réponse
     */
    public void getExportByPopMin(int min, HttpServletResponse response) throws FunctionalException, IOException {
        List<Ville> villes = getVilleService.findByPopulationGreaterThan(min);
        String filename = "villes_population_min_" + min + ".csv";

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (
                PrintWriter writer = response.getWriter()) {
            writer.write('\uFEFF');
            writer.println("Nom;Population;Code Département;Nom Département");

            for (Ville ville : villes) {
                String line = String.format(
                        "\"%s\";%d;\"%s\";\"%s\"",
                        ville.getNom().replace("\"", "\"\""), // Échapper les guillemets doubles dans les noms
                        ville.getNbHabitants(),
                        ville.getDepartement().getCode(),
                        ville.getDepartement().getNom().replace("\"", "\"\"")
                );
                writer.println(line);
            }
        }
        response.flushBuffer();;
    }

}
