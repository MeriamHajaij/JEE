package com.example.stats;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatistiquesController {

    private final StatistiquesConsumer stats;

    public StatistiquesController(StatistiquesConsumer stats) {
        this.stats = stats;
    }

    // GET /stats/produits/PC  -> nombre total de commandes du produit
    @GetMapping("/produits/{produit}")
    public Map<String, Object> produit(@PathVariable String produit) {
        return Map.of("produit", produit, "nombreCommandes", stats.nbCommandes(produit));
    }

    // GET /stats/ca/2026-11 -> chiffre d'affaires du mois
    @GetMapping("/ca/{mois}")
    public Map<String, Object> ca(@PathVariable String mois) {
        return Map.of("mois", mois, "chiffreAffaires", stats.ca(mois));
    }

    @GetMapping
    public Map<String, Object> tout() {
        return stats.tout();
    }
}
