package com.example.philo.kafka.superviseur;

/** Message philosophe -> superviseur (topic philo-demandes). type = DEMANDE | LIBERATION | FIN */
public record Demande(String session, int philo, String type) {
}
