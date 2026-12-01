package com.example.philo.kafka.distribue;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

@SpringBootApplication
public class PhilosopheDistribueKafkaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhilosopheDistribueKafkaApplication.class, args);
    }

    @Bean
    NewTopic messages() { return TopicBuilder.name("philo-messages").partitions(5).replicas(1).build(); }
}
