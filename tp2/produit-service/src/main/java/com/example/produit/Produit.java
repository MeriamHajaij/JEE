package com.example.produit;

// Un record Java = classe immuable (id, nom, prix) sérialisée automatiquement en JSON
public record Produit(Long id, String nom, double prix) {
}
