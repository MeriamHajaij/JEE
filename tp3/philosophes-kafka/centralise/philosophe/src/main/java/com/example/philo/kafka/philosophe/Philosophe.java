package com.example.philo.kafka.philosophe;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class Philosophe {

    @Value("${philo.id}") int id;
    @Value("${philo.repas:3}") int repas;
    @Value("${philo.session}") String session;

    private final KafkaTemplate<String, Demande> kafka;
    private final ApplicationContext ctx;
    private final BlockingQueue<Reponse> accords = new LinkedBlockingQueue<>();

    public Philosophe(KafkaTemplate<String, Demande> kafka, ApplicationContext ctx) {
        this.kafka = kafka;
        this.ctx = ctx;
    }

    // Chaque philosophe a son propre groupe -> il reçoit toutes les réponses et garde les siennes
    @KafkaListener(topics = "philo-reponses", groupId = "philosophe-${philo.id}-${philo.session}")
    public void reponse(Reponse r) {
        if (r.philo() == id && session.equals(r.session())) accords.offer(r);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void demarrer() {
        new Thread(this::vivre, "philosophe-" + id).start();
    }

    private void vivre() {
        try {
            for (int r = 1; r <= repas; r++) {
                etat("RÉFLÉCHIT");
                pause(1000, 3000);
                etat("ATTEND (demande publiée dans Kafka)");
                envoyer("DEMANDE");
                accords.take();                          // bloque jusqu'à l'ACCORD du superviseur
                etat("MANGE (repas " + r + "/" + repas + ")");
                pause(1000, 2000);
                envoyer("LIBERATION");
            }
            envoyer("FIN");
            etat("FIN : se retire");
            Thread.sleep(500);                           // laisser partir le dernier message
            System.exit(SpringApplication.exit(ctx, () -> 0));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void envoyer(String type) {
        // clé = id : les messages d'un même philosophe restent ordonnés
        kafka.send("philo-demandes", String.valueOf(id), new Demande(session, id, type));
    }

    private void etat(String e) {
        System.out.printf("[%tT] Philosophe %d : %s%n", System.currentTimeMillis(), id, e);
    }

    private static void pause(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max));
    }
}
