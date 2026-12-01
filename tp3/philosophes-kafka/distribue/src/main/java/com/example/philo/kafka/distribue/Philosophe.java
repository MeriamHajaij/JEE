package com.example.philo.kafka.distribue;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;

/**
 * Version distribuée via Kafka : aucun superviseur, chaque philosophe publie des messages
 * adressés à un voisin (clé = destinataire) et lit ceux qui lui sont adressés.
 * Anti-interblocage : ordre global (on prend d'abord la plus petite fourchette).
 */
@Component
public class Philosophe {

    static final int N = 5;
    static final String TOPIC = "philo-messages";

    @Value("${philo.id}") int id;
    @Value("${philo.repas:3}") int repas;
    @Value("${philo.session}") String session;
    @Value("${philo.ordre-global:true}") boolean ordreGlobal;

    private final KafkaTemplate<String, Message> kafka;
    private final ApplicationContext ctx;
    private final Map<Integer, CompletableFuture<Void>> enAttente = new ConcurrentHashMap<>();
    private final CountDownLatch voisinGaucheFini = new CountDownLatch(1);
    private MaFourchette maFourchette;

    public Philosophe(KafkaTemplate<String, Message> kafka, ApplicationContext ctx) {
        this.kafka = kafka;
        this.ctx = ctx;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void demarrer() {
        new Thread(this::vivre, "philosophe-" + id).start();
    }

    private synchronized MaFourchette fourchette() {
        if (maFourchette == null) {
            maFourchette = new MaFourchette(dest -> {
                if (dest == id) accordRecu(id);                                // je me la donne
                else envoyer("ACCORD", dest, id);                              // je la prête
            });
        }
        return maFourchette;
    }

    @KafkaListener(topics = TOPIC, groupId = "philo-distribue-${philo.id}-${philo.session}")
    public void recevoir(Message m) {
        if (m.a() != id || !session.equals(m.session())) return;
        switch (m.type()) {
            case "DEMANDE" -> fourchette().demander(m.de());
            case "RENDUE"  -> fourchette().rendre();
            case "ACCORD"  -> accordRecu(m.fourchette());
            case "FIN"     -> { etat("reçoit FIN de " + m.de()); voisinGaucheFini.countDown(); }
            default -> { }
        }
    }

    private void accordRecu(int f) {
        CompletableFuture<Void> cf = enAttente.remove(f);
        if (cf != null) cf.complete(null);
    }

    private void vivre() {
        try {
            int g = id, d = (id + 1) % N;
            int premiere = ordreGlobal ? Math.min(g, d) : g;
            int seconde  = ordreGlobal ? Math.max(g, d) : d;
            for (int r = 1; r <= repas; r++) {
                etat("RÉFLÉCHIT");
                pause(1000, 3000);
                etat("ATTEND fourchette " + premiere);
                prendre(premiere);
                etat("a " + premiere + ", ATTEND fourchette " + seconde);
                prendre(seconde);
                etat("MANGE (repas " + r + "/" + repas + ")");
                pause(1000, 2000);
                rendre(seconde);
                rendre(premiere);
            }
            etat("a fini de manger");
            envoyer("FIN", d, -1);                 // le voisin de droite n'a plus à garder sa fourchette pour moi
            voisinGaucheFini.await();              // je garde MA fourchette tant que mon voisin gauche mange
            etat("FIN : se retire");
            Thread.sleep(500);
            System.exit(SpringApplication.exit(ctx, () -> 0));
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }
    }

    private void prendre(int f) throws Exception {
        CompletableFuture<Void> cf = new CompletableFuture<>();
        enAttente.put(f, cf);
        if (f == id) fourchette().demander(id);
        else envoyer("DEMANDE", f, f);             // le propriétaire de la fourchette f est le philosophe f
        cf.get();
    }

    private void rendre(int f) {
        if (f == id) fourchette().rendre();
        else envoyer("RENDUE", f, f);
    }

    private void envoyer(String type, int dest, int fourchette) {
        kafka.send(TOPIC, String.valueOf(dest), new Message(session, type, id, dest, fourchette));
    }

    private void etat(String e) {
        System.out.printf("[%tT] Philosophe %d : %s%n", System.currentTimeMillis(), id, e);
    }

    private static void pause(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max));
    }
}
