package com.example.philo.distribue;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Version DISTRIBUÉE : pas de superviseur.
 * Philosophe i écoute sur le port basePort+i et parle directement à ses voisins.
 *  - fourchette gauche = i         (possédée par moi)
 *  - fourchette droite = (i+1)%N   (possédée par mon voisin de droite)
 *
 * Anti-interblocage : ORDRE GLOBAL sur les ressources (Dijkstra). Chacun prend
 * d'abord la fourchette de plus petit numéro. Le philosophe 4 prend donc la 0
 * avant la 4 : le cycle d'attente 0->1->2->3->4->0 devient impossible.
 */
@Component
public class Philosophe {

    static final int N = 5;

    @Value("${philo.id}") int id;
    @Value("${philo.repas:3}") int repas;
    @Value("${philo.base-port:9100}") int basePort;
    @Value("${philo.ordre-global:true}") boolean ordreGlobal;   // false => démontre l'interblocage

    private final MaFourchette maFourchette;
    private final ApplicationContext ctx;
    private final CountDownLatch voisinGaucheFini = new CountDownLatch(1);

    public Philosophe(MaFourchette maFourchette, ApplicationContext ctx) {
        this.maFourchette = maFourchette;
        this.ctx = ctx;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void demarrer() {
        new Thread(this::vivre, "philosophe-" + id).start();  // le serveur web continue de répondre
    }

    private void vivre() {
        try {
            int gauche = id, droite = (id + 1) % N;
            int premiere = ordreGlobal ? Math.min(gauche, droite) : gauche;
            int seconde  = ordreGlobal ? Math.max(gauche, droite) : droite;

            for (int r = 1; r <= repas; r++) {
                etat("RÉFLÉCHIT");
                pause(1000, 3000);
                etat("ATTEND fourchette " + premiere);
                prendre(premiere);
                etat("a la fourchette " + premiere + ", ATTEND fourchette " + seconde);
                prendre(seconde);
                etat("MANGE (repas " + r + "/" + repas + ")");
                pause(1000, 2000);
                rendre(seconde);
                rendre(premiere);
            }
            etat("a fini de manger");
            // Je préviens mon voisin de droite : je n'ai plus besoin de SA fourchette
            appeler((id + 1) % N, "/voisin/fin?de=" + id);
            // Je dois rester en ligne tant que mon voisin de gauche peut demander MA fourchette
            voisinGaucheFini.await();
            etat("FIN : se retire");
            System.exit(SpringApplication.exit(ctx, () -> 0));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    void voisinGaucheTermine(int de) {
        etat("reçoit FIN de son voisin " + de);
        voisinGaucheFini.countDown();
    }

    private void prendre(int f) throws InterruptedException {
        if (f == id) {
            while (!maFourchette.prendre(60)) { /* on réessaie */ }
        } else {
            while (!Boolean.TRUE.equals(appeler(f, "/fourchette/prendre?demandeur=" + id))) {
                Thread.sleep(200);
            }
        }
    }

    private void rendre(int f) throws InterruptedException {
        if (f == id) maFourchette.rendre();
        else appeler(f, "/fourchette/rendre?demandeur=" + id);
    }

    /** Appel REST au philosophe j ; réessaie tant qu'il n'est pas démarré. */
    private Boolean appeler(int j, String chemin) throws InterruptedException {
        RestClient client = RestClient.create("http://localhost:" + (basePort + j));
        while (true) {
            try {
                return client.post().uri(chemin).retrieve().body(Boolean.class);
            } catch (ResourceAccessException e) {
                etat("voisin " + j + " injoignable, nouvel essai...");
                Thread.sleep(1000);
            }
        }
    }

    private void etat(String e) {
        System.out.printf("[%tT] Philosophe %d : %s%n", System.currentTimeMillis(), id, e);
    }

    private static void pause(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max));
    }
}
