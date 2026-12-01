package com.example.servicea.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServiceARestController {

    @Value("${server.port}")
    private String port;

    @GetMapping("/helloWorld")
    public String helloWorld() {
        // (ajout par rapport au guide : le port, pour voir quelle instance répond)
        return "Hello world from Service A! (port " + port + ")";
    }
}
