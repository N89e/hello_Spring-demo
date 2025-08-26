package fr.digi.hello.services;

import org.springframework.context.annotation.Bean;

public interface HelloService {
    @Bean
    String salutations();
}
