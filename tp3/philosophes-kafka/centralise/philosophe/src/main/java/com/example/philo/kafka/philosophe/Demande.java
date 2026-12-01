package com.example.philo.kafka.philosophe;

/** Message philosophe -> superviseur (topic philo-demandes). type = DEMANDE | LIBERATION | FIN */
public record Demande(String session, int philo, String type) {
}
