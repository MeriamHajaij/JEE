package com.example.hello;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    // Port réel de l'instance : utile pour voir QUELLE instance a répondu
    @Value("${server.port:8080}")
    private String port;

    // GET /hello?name=Alice  -> "Hello Alice !"
    // GET /hello             -> "Hello World !"
    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "World") String name) {
        System.out.println("[instance port " + port + "] requête reçue pour name=" + name);
        return "Hello " + name + " !";
    }
}
