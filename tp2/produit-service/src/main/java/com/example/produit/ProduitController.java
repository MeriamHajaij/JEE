package com.example.produit;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/produits")
public class ProduitController {

    // "Base de données" en mémoire. ConcurrentHashMap car plusieurs requêtes
    // peuvent arriver en même temps (un thread Tomcat par requête).
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>(Map.of(
            1L, new Produit(1L, "Ordinateur", 1200),
            2L, new Produit(2L, "Souris", 25),
            3L, new Produit(3L, "Ecran", 300)
    ));

    // GET /produits  -> liste de tous les produits
    @GetMapping
    public Collection<Produit> tous() {
        return produits.values();
    }

    // GET /produits/{id} -> recherche d'un produit par identifiant
    @GetMapping("/{id}")
    public ResponseEntity<Produit> parId(@PathVariable Long id) {
        Produit p = produits.get(id);
        return p == null ? ResponseEntity.notFound().build()   // 404
                         : ResponseEntity.ok(p);                // 200 + JSON
    }

    // POST /produits  (corps JSON) -> création d'un produit
    @PostMapping
    public ResponseEntity<Produit> creer(@RequestBody Produit produit) {
        produits.put(produit.id(), produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(produit); // 201
    }
}
