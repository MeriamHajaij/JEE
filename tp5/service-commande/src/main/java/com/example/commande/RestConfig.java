package com.example.commande;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestConfig {

    // NB : sans timeout configuré, RestTemplate attend INDÉFINIMENT une réponse (cf. §8)
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
