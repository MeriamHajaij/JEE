package com.example.philo.kafka.superviseur;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Superviseur piloté par les événements Kafka.
 * Différence avec la version REST : le philosophe n'a plus besoin de "redemander" (polling).
 * Sa demande reste dans la file du superviseur ; l'ACCORD lui est publié dès que possible.
 * Le listener traite les messages UN PAR UN (1 partition, 1 thread) : pas de concurrence.
 */
@Component
public class Superviseur {

    static final int N = 5;

    private final KafkaTemplate<String, Reponse> kafka;
    private final boolean[] occupee = new boolean[N];
    private final List<Integer> fileAttente = new ArrayList<>();   // FIFO
    private final List<Integer> ordreService = new ArrayList<>();
    private final Set<Integer> termines = new TreeSet<>();

    @Value("${philo.session}")
    private String session;

    public Superviseur(KafkaTemplate<String, Reponse> kafka) {
        this.kafka = kafka;
    }

    @KafkaListener(topics = "philo-demandes", groupId = "superviseur-${philo.session}")
    public synchronized void recevoir(Demande d) {
        if (!session.equals(d.session())) return;          // message d'une ancienne exécution
        int p = d.philo();
        switch (d.type()) {
            case "DEMANDE" -> {
                fileAttente.add(p);
                System.out.println("Philosophe " + p + " demande. File = " + fileAttente);
            }
            case "LIBERATION" -> {
                occupee[p] = false;
                occupee[(p + 1) % N] = false;
                System.out.println("<<< Philosophe " + p + " libère ses fourchettes");
            }
            case "FIN" -> {
                termines.add(p);
                System.out.println("Philosophe " + p + " s'est retiré. Terminés : " + termines);
                if (termines.size() == N) {
                    System.out.println("=== Tous ont mangé. Ordre de service : " + ordreService + " ===");
                }
            }
            default -> System.out.println("Type inconnu : " + d);
        }
        servir();
    }

    /** Parcourt la file dans l'ordre d'arrivée. Un philosophe bloqué "réserve" ses fourchettes. */
    private void servir() {
        Set<Integer> reservees = new HashSet<>();
        Iterator<Integer> it = fileAttente.iterator();
        while (it.hasNext()) {
            int p = it.next();
            int g = p, dr = (p + 1) % N;
            boolean possible = !occupee[g] && !occupee[dr] && !reservees.contains(g) && !reservees.contains(dr);
            if (possible) {
                occupee[g] = true;
                occupee[dr] = true;
                it.remove();
                ordreService.add(p);
                System.out.println(">>> ACCORD au philosophe " + p + " | occupées = " + Arrays.toString(occupee));
                kafka.send("philo-reponses", String.valueOf(p), new Reponse(session, p, true));
            } else {
                reservees.add(g);
                reservees.add(dr);
            }
        }
    }
}
