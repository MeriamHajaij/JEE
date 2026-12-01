package com.example.stats;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class StatistiquesConsumer {

    private final Map<String, Integer> commandesParProduit = new ConcurrentHashMap<>();
    private final Map<String, Double> caParMois = new ConcurrentHashMap<>();   // clé "2026-11"

    // Groupe DIFFÉRENT de clients-service -> reçoit lui aussi TOUS les événements
    @KafkaListener(topics = "commandes-creees", groupId = "${app.kafka.group-id:statistiques-group}")
    public void consommer(CommandeEvent e) {
        commandesParProduit.merge(e.produit(), 1, Integer::sum);
        String mois = e.date().substring(0, 7);                 // "2026-11-11" -> "2026-11"
        caParMois.merge(mois, e.montant(), Double::sum);

        System.out.printf("[stats] %s : %d commande(s) | CA %s = %.2f€%n",
                e.produit(), commandesParProduit.get(e.produit()), mois, caParMois.get(mois));
    }

    public int nbCommandes(String produit) {
        return commandesParProduit.getOrDefault(produit, 0);
    }

    public double ca(String mois) {
        return caParMois.getOrDefault(mois, 0.0);
    }

    public Map<String, Object> tout() {
        return Map.of("commandesParProduit", commandesParProduit, "caParMois", caParMois);
    }
}
