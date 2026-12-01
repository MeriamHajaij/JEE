package com.example.client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/client")
public class ClientController {
    private final RestTemplate restTemplate;
    private final String produitServiceUrl;

    public ClientController(RestTemplate restTemplate,
                            @Value("${produit.service.url}") String produitServiceUrl) {
        this.restTemplate = restTemplate;
        this.produitServiceUrl = produitServiceUrl;
    }

    @GetMapping("/produit/{id}")
    public ResponseEntity<?> produit(@PathVariable Long id) {
        try {
            Produit p = restTemplate.getForObject(produitServiceUrl + "/produits/{id}", Produit.class, id);
            return ResponseEntity.ok(p);
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produit " + id + " introuvable");
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("produit-service indisponible : " + e.getMessage());
        }
    }
}
