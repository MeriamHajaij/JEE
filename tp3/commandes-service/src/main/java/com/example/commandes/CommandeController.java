package com.example.commandes;

import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/commandes")
public class CommandeController {

    private final KafkaTemplate<String, CommandeEvent> kafkaTemplate;
    private final AtomicLong sequence = new AtomicLong(0);

    public CommandeController(KafkaTemplate<String, CommandeEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * POST /commandes  {"clientId":2,"produit":"PC","montant":1200}
     * -> publie un CommandeEvent dans "commandes-creees". Aucun appel REST vers clients-service !
     */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CommandeEvent creer(@RequestBody NouvelleCommande c) {
        String date = (c.date() != null) ? c.date() : LocalDate.now().toString();
        CommandeEvent event = new CommandeEvent(sequence.incrementAndGet(), c.clientId(),
                c.produit(), c.montant(), date);

        // Clé = client_id : toutes les commandes d'un même client vont dans la même
        // partition -> elles sont consommées dans l'ordre.
        kafkaTemplate.send(CommandesServiceApplication.TOPIC, String.valueOf(c.clientId()), event)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        System.err.println("Echec d'envoi : " + ex.getMessage());
                    } else {
                        System.out.printf("Publié %s -> partition %d, offset %d%n", event,
                                res.getRecordMetadata().partition(), res.getRecordMetadata().offset());
                    }
                });
        return event;
    }
}
