package com.example.philo.kafka.superviseur;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@SpringBootApplication
public class SuperviseurKafkaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SuperviseurKafkaApplication.class, args);
    }

    @Bean
    NewTopic demandes() { return TopicBuilder.name("philo-demandes").partitions(1).replicas(1).build(); }

    @Bean
    NewTopic reponses() { return TopicBuilder.name("philo-reponses").partitions(1).replicas(1).build(); }
}
