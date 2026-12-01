package com.example.commande;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;

/** Affiche dans la console les tentatives (Retry) et les changements d'état (Circuit Breaker). */
@Configuration
public class ResilienceLogs {

    @Bean
    ApplicationRunner brancherLogs(CircuitBreakerRegistry cbRegistry, RetryRegistry retryRegistry) {
        return args -> {
            cbRegistry.circuitBreaker("clientService").getEventPublisher()
                    .onStateTransition(e -> System.out.println(LocalTime.now()
                            + "  *** CircuitBreaker : " + e.getStateTransition()))
                    .onCallNotPermitted(e -> System.out.println(LocalTime.now()
                            + "  *** CircuitBreaker OPEN : appel bloqué sans contacter service-client"));
            retryRegistry.retry("clientService").getEventPublisher()
                    .onRetry(e -> System.out.println(LocalTime.now() + "  ... Retry : tentative "
                            + (e.getNumberOfRetryAttempts() + 1) + " après " + e.getLastThrowable().getClass().getSimpleName()));
        };
    }
}
