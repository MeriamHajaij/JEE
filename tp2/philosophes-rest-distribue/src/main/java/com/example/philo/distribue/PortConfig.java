package com.example.philo.distribue;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.server.ConfigurableWebServerFactory;
import org.springframework.stereotype.Component;

/** Port HTTP = basePort + id (philosophe 0 -> 9100, 1 -> 9101, ...). */
@Component
public class PortConfig implements WebServerFactoryCustomizer<ConfigurableWebServerFactory> {

    @Value("${philo.id}") int id;
    @Value("${philo.base-port:9100}") int basePort;

    @Override
    public void customize(ConfigurableWebServerFactory factory) {
        factory.setPort(basePort + id);
    }
}
