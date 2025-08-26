//package fr.digi.hello;
//
//import fr.digi.hello.services.ApiService;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.boot.WebApplicationType;
//import org.springframework.context.annotation.Bean;
//
//@SpringBootApplication
//public class DepartementUpdaterApplication {
//
//    public static void main(String[] args) {
//        SpringApplication app = new SpringApplication(DepartementUpdaterApplication.class);
//        app.setWebApplicationType(WebApplicationType.NONE);
//        app.run(args);
//    }
//
//    @Bean
//    public CommandLineRunner run(ApiService apiService) {
//        return args -> {
//            try {
//                apiService.updateDepartementsFromApi();
//                System.out.println("Mise à jour des départements terminée.");
//            } catch (Exception e) {
//                System.err.println("Erreur lors de la mise à jour : " + e.getMessage());
//                e.printStackTrace();
//            } finally {
//                // Ferme proprement l'application
//                System.exit(0);
//            }
//        };
//    }
//
//}
