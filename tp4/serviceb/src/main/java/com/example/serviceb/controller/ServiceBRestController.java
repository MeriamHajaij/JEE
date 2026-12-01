package com.example.serviceb.controller;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
public class ServiceBRestController {

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;            // client "normal" (version du guide)
    private final RestClient loadBalancedClient;    // extension

    public ServiceBRestController(DiscoveryClient discoveryClient,
                                  @LoadBalanced RestClient.Builder lbBuilder) {
        this.discoveryClient = discoveryClient;
        this.restClient = RestClient.create();
        this.loadBalancedClient = lbBuilder.build();
    }

    // ---- Version du guide spring.io ----
    @GetMapping("/helloEureka")
    public String helloWorld() {
        // 1) on demande à Eureka OÙ se trouve "servicea" (on ne connaît que son NOM)
        ServiceInstance serviceInstance = discoveryClient.getInstances("servicea").get(0);
        // 2) on l'appelle à l'adresse obtenue (ex : http://192.168.1.10:8081)
        return restClient.get()
                .uri(serviceInstance.getUri() + "/helloWorld")
                .retrieve()
                .body(String.class);
    }

    // ---- Extensions pour mieux comprendre ----
    // Liste des instances connues d'Eureka pour servicea
    @GetMapping("/instances")
    public List<String> instances() {
        return discoveryClient.getInstances("servicea").stream()
                .map(i -> i.getInstanceId() + " -> " + i.getUri())
                .toList();
    }

    // Répartition de charge automatique (Spring Cloud LoadBalancer, round-robin)
    @GetMapping("/helloLB")
    public String helloLoadBalanced() {
        return loadBalancedClient.get()
                .uri("http://servicea/helloWorld")      // "servicea" = nom Eureka, pas un hôte DNS
                .retrieve()
                .body(String.class);
    }
}
