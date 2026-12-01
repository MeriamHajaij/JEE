package com.example.philo.superviseur;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class FourchettesController {

    private final Table table;

    public FourchettesController(Table table) {
        this.table = table;
    }

    // POST /fourchettes/prendre?philo=2  -> true (servi) ou false (doit réessayer)
    @PostMapping("/fourchettes/prendre")
    public boolean prendre(@RequestParam int philo) {
        return table.demander(philo);
    }

    // POST /fourchettes/rendre?philo=2
    @PostMapping("/fourchettes/rendre")
    public void rendre(@RequestParam int philo) {
        table.rendre(philo);
    }

    // POST /fin?philo=2 : le philosophe se retire
    @PostMapping("/fin")
    public void fin(@RequestParam int philo) {
        table.fin(philo);
    }

    // GET /etat : pour observer la table
    @GetMapping("/etat")
    public Map<String, Object> etat() {
        return table.etat();
    }
}
