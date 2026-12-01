package com.example.philo.kafka.philosophe;

/** Message superviseur -> philosophe (topic philo-reponses). */
public record Reponse(String session, int philo, boolean accord) {
}
