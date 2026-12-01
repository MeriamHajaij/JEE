package com.example.philo.kafka.superviseur;

/** Message superviseur -> philosophe (topic philo-reponses). */
public record Reponse(String session, int philo, boolean accord) {
}
