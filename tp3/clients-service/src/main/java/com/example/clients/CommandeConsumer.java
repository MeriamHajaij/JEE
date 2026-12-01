package com.example.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CommandeConsumer {

    // Données propres au micro-service clients
    private final Map<Long, Client> clients = Map.of(
            1L, new Client(1L, "Alice", "alice@mail.com"),
            2L, new Client(2L, "Bob", "bob@mail.com"),
            3L, new Client(3L, "Chloé", "chloe@mail.com"));

    // Nombre total de commandes par client (état local, en mémoire)
    private final Map<Long, Integer> nbCommandes = new ConcurrentHashMap<>();

    @Value("${server.port}")
    private String port;

    // groupId paramétrable : utile pour l'expérience des groupes (§1.8)
    @KafkaListener(topics = "commandes-creees", groupId = "${app.kafka.group-id:clients-group}")
    public void consommer(@Payload CommandeEvent e,
                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        Client c = clients.getOrDefault(e.clientId(), new Client(e.clientId(), "Inconnu", "-"));
        int total = nbCommandes.merge(e.clientId(), 1, Integer::sum);

        System.out.printf("[clients:%s] partition=%d offset=%d | commande %d : client %s (%s) a acheté %s pour %.2f€ | total commandes de %s = %d%n",
                port, partition, offset, e.commandeId(), c.nom(), c.email(), e.produit(), e.montant(), c.nom(), total);
    }

    public Map<Long, Integer> getNbCommandes() {
        return nbCommandes;
    }
}
