package com.example.philo.kafka.distribue;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.IntConsumer;

/**
 * Fourchette i, possédée par le philosophe i. File FIFO des demandeurs (anti-famine).
 * "accorder" est appelé avec l'id du philosophe à qui la fourchette est donnée.
 */
public class MaFourchette {

    private boolean occupee = false;
    private final Deque<Integer> attente = new ArrayDeque<>();
    private final IntConsumer accorder;

    public MaFourchette(IntConsumer accorder) {
        this.accorder = accorder;
    }

    public synchronized void demander(int demandeur) {
        if (!occupee) {
            occupee = true;
            accorder.accept(demandeur);
        } else {
            attente.addLast(demandeur);
        }
    }

    public synchronized void rendre() {
        Integer suivant = attente.pollFirst();
        if (suivant == null) occupee = false;
        else accorder.accept(suivant);          // passe directement au suivant
    }
}
