package com.example.philo.philosophe;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Un philosophe = un micro-service. Lancer 5 fois avec --philo.id=0..4.
 * Pas de serveur web (web-application-type=none) : le philosophe est uniquement CLIENT REST.
 * Quand la méthode run() se termine, l'application s'arrête : le philosophe "se retire".
 */
@SpringBootApplication
public class PhilosopheApplication implements CommandLineRunner {

    @Value("${philo.id}")
    private int id;
    @Value("${philo.repas:3}")
    private int repas;
    @Value("${superviseur.url:http://localhost:9000}")
    private String superviseurUrl;

    public static void main(String[] args) {
        SpringApplication.run(PhilosopheApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestClient rest = RestClient.create(superviseurUrl);

        for (int r = 1; r <= repas; r++) {
            etat("RÉFLÉCHIT");
            pause(1000, 3000);

            etat("ATTEND ses fourchettes");
            int essais = 0;
            while (!Boolean.TRUE.equals(rest.post().uri("/fourchettes/prendre?philo={p}", id)
                    .retrieve().body(Boolean.class))) {
                essais++;
                Thread.sleep(300);          // on redemande (polling)
            }

            etat("MANGE (repas " + r + "/" + repas + ", après " + essais + " refus)");
            pause(1000, 2000);

            rest.post().uri("/fourchettes/rendre?philo={p}", id).retrieve().toBodilessEntity();
        }

        rest.post().uri("/fin?philo={p}", id).retrieve().toBodilessEntity();
        etat("FIN : se retire de la table");
    }

    private void etat(String e) {
        System.out.printf("[%tT] Philosophe %d : %s%n", System.currentTimeMillis(), id, e);
    }

    private static void pause(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max));
    }
}
