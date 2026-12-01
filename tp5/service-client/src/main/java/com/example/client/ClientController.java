package com.example.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clients")
public class ClientController {

    // §8 "service lent" : au lieu de modifier le code, lancer avec --client.latence-ms=10000
    // (équivalent au Thread.sleep(10000) du sujet)
    @Value("${client.latence-ms:0}")
    private long latenceMs;

    @GetMapping("/{id}")
    public Client getClient(@PathVariable Long id) throws InterruptedException {
        if (latenceMs > 0) {
            System.out.println("Requête client " + id + " : je simule une latence de " + latenceMs + " ms");
            Thread.sleep(latenceMs);
        }
        return new Client(id, "Alice");
    }
}
