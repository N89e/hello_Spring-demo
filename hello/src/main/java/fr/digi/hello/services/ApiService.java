package fr.digi.hello.services;

import fr.digi.hello.items.Departement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;

@Service
public class ApiService {

    private static final Logger logger = LoggerFactory.getLogger(ApiService.class);

    private final WebClient webClient;

    // Injection de WebClient via constructeur pour faciliter tests et configuration
    public ApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://geo.api.gouv.fr").build();
    }

    public void updateDepartementsFromApi() {
        //Si je veux visualiser au format JSON
        List<Departement> departements = Arrays.asList(
                webClient.get()
                        .uri("/departements")
                        .retrieve()
                        .bodyToMono(Departement[].class)
                        .block()
        );

        if (departements == null || departements.isEmpty()) {
            logger.warn("Aucun département récupéré depuis l'API externe !");
            return;
        }

        String header = String.format("| %-10s | %-40s |", "Code", "Nom du département");
        logger.info(header);
        logger.info("|------------|------------------------------------------|");

        for (Departement dept : departements) {
            String line = String.format("| %-10s | %-40s |", dept.getCode(), dept.getNom());
            logger.info(line);
        }

        logger.info("Fin de la liste des départements.");
    }
}
