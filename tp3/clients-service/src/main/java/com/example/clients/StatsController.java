package com.example.clients;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatsController {

    private final CommandeConsumer consumer;

    public StatsController(CommandeConsumer consumer) {
        this.consumer = consumer;
    }

    // GET /clients/commandes -> {clientId: nombre de commandes}
    @GetMapping("/clients/commandes")
    public Map<Long, Integer> nbCommandes() {
        return consumer.getNbCommandes();
    }
}
