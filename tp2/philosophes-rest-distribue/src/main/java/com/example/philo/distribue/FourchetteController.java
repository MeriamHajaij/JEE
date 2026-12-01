package com.example.philo.distribue;

import org.springframework.web.bind.annotation.*;

/** API REST exposée par CHAQUE philosophe à ses voisins. */
@RestController
public class FourchetteController {

    private final MaFourchette fourchette;
    private final Philosophe philosophe;

    public FourchetteController(MaFourchette fourchette, Philosophe philosophe) {
        this.fourchette = fourchette;
        this.philosophe = philosophe;
    }

    // Le voisin demande ma fourchette : la requête BLOQUE (max 60 s) jusqu'à ce qu'elle soit libre
    @PostMapping("/fourchette/prendre")
    public boolean prendre(@RequestParam int demandeur) throws InterruptedException {
        return fourchette.prendre(60);
    }

    @PostMapping("/fourchette/rendre")
    public void rendre(@RequestParam int demandeur) {
        fourchette.rendre();
    }

    // Le voisin de gauche m'annonce qu'il a fini : il n'a plus besoin de ma fourchette
    @PostMapping("/voisin/fin")
    public void voisinFini(@RequestParam int de) {
        philosophe.voisinGaucheTermine(de);
    }
}
