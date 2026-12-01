package com.example.philo.distribue;

import org.springframework.stereotype.Component;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Le philosophe i POSSÈDE la fourchette i (sa fourchette gauche).
 * Elle est partagée avec le voisin de gauche (i-1) pour qui c'est la fourchette droite.
 *
 * Semaphore(1, true) : un seul détenteur, et file d'attente FIFO équitable
 * (fair = true) -> pas de famine sur cette fourchette.
 * On utilise un sémaphore plutôt qu'un ReentrantLock car la prise et la libération
 * arrivent par deux requêtes HTTP différentes, donc deux threads différents.
 */
@Component
public class MaFourchette {

    private final Semaphore semaphore = new Semaphore(1, true);

    public boolean prendre(long timeoutSecondes) throws InterruptedException {
        return semaphore.tryAcquire(timeoutSecondes, TimeUnit.SECONDS);
    }

    public void rendre() {
        semaphore.release();
    }
}
