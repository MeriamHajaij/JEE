package com.example.commande;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalTime;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commandes")
public class CommandeController {

    private static final String URL_CLIENT = "http://localhost:8081/clients/1";
    private final RestTemplate restTemplate;

    public CommandeController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private String appelerServiceClient(Long id) {
        System.out.println(LocalTime.now() + "  -> appel de service-client (commande " + id + ")");
        Client client = restTemplate.getForObject(URL_CLIENT, Client.class);
        return "Commande " + id + " pour le client " + client.nom();
    }

    // ------------------------------------------------------------------
    // §3-4 : version SANS protection (pour observer la panne)
    // ------------------------------------------------------------------
    @GetMapping("/sans-protection/{id}")
    public String sansProtection(@PathVariable Long id) {
        return appelerServiceClient(id);
    }

    // ------------------------------------------------------------------
    // §5-7 : Retry + Circuit Breaker + Fallback
    //
    // Ordre d'exécution Resilience4j : Retry( CircuitBreaker( TimeLimiter( méthode ) ) )
    // Le fallback est placé sur @Retry (la couche la plus EXTERNE) : ainsi Retry voit
    // bien les échecs et réessaie. Si on met le fallback sur @CircuitBreaker (comme dans
    // l'énoncé), le CircuitBreaker "avale" l'exception, Retry voit un succès et
    // n'effectue qu'UNE seule tentative.
    // ------------------------------------------------------------------
    @Retry(name = "clientService", fallbackMethod = "clientFallback")
    @CircuitBreaker(name = "clientService")
    @GetMapping("/{id}")
    public String getCommande(@PathVariable Long id) {
        return appelerServiceClient(id);
    }

    // Même signature que la méthode protégée + un Throwable en dernier paramètre
    public String clientFallback(Long id, Throwable exception) {
        System.out.println(LocalTime.now() + "  <- FALLBACK (" + exception.getClass().getSimpleName() + ")");
        return "Service Client indisponible. Commande " + id + " traitée en mode dégradé. ["
                + exception.getClass().getSimpleName() + "]";
    }

    // ------------------------------------------------------------------
    // §9-10 : Timeout. @TimeLimiter exige une méthode ASYNCHRONE (CompletableFuture)
    // ------------------------------------------------------------------
    @Retry(name = "clientService", fallbackMethod = "clientFallbackAsync")
    @CircuitBreaker(name = "clientService")
    @TimeLimiter(name = "clientService")
    @GetMapping("/async/{id}")
    public CompletableFuture<String> getCommandeAsync(@PathVariable Long id) {
        return CompletableFuture.supplyAsync(() -> appelerServiceClient(id));
    }

    public CompletableFuture<String> clientFallbackAsync(Long id, Throwable exception) {
        return CompletableFuture.completedFuture(clientFallback(id, exception));
    }
}
