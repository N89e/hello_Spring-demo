package fr.digi.hello.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de gestion des villes")
                        .version("1.0")
                        .description("Cette API fournit des opérations CRUD et de recherche sur les villes.")
                        .contact(new Contact()
                                .name("Ton Nom")
                                .email("ton.email@example.com")
                        )
                );
    }
}
