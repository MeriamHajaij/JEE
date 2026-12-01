package com.example.commandes;

/** Corps JSON reçu par POST /commandes. "date" est optionnelle (aujourd'hui par défaut). */
public record NouvelleCommande(Long clientId, String produit, double montant, String date) {
}
