package com.example.philo.kafka.distribue;

/**
 * Message échangé DIRECTEMENT entre voisins via le topic philo-messages.
 * type = DEMANDE (de veut la fourchette) | ACCORD (fourchette prêtée) | RENDUE | FIN
 */
public record Message(String session, String type, int de, int a, int fourchette) {
}
