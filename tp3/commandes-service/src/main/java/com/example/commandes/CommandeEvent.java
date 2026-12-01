package com.example.commandes;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Evénement publié dans le topic "commandes-creees".
 * JSON : {"commande_id":10,"client_id":2,"produit":"PC","montant":1200,"date":"2026-11-11"}
 * Le champ "date" (yyyy-MM-dd) a été AJOUTÉ pour permettre le calcul du CA par mois (§1.7).
 */
public record CommandeEvent(
        @JsonProperty("commande_id") Long commandeId,
        @JsonProperty("client_id") Long clientId,
        String produit,
        double montant,
        String date) {
}
