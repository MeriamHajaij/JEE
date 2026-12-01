package com.example.philo.superviseur;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Etat partagé géré par le superviseur : les 5 fourchettes.
 * Philosophe p utilise la fourchette gauche p et la fourchette droite (p+1)%5.
 *
 * - Anti-interblocage : les DEUX fourchettes sont attribuées en une seule opération
 *   atomique (synchronized). Un philosophe ne garde jamais une seule fourchette
 *   en attendant l'autre -> la condition "hold and wait" de Coffman est cassée.
 * - Anti-famine : file d'attente FIFO. Un philosophe n'est servi que si aucun
 *   voisin arrivé AVANT lui n'attend une de ses fourchettes. Le plus ancien
 *   demandeur ne peut donc pas être doublé indéfiniment.
 */
@Component
public class Table {

    public static final int N = 5;

    private final boolean[] occupee = new boolean[N];
    private final List<Integer> fileAttente = new ArrayList<>();
    private final List<Integer> ordreService = new ArrayList<>();
    private final Set<Integer> termines = new TreeSet<>();

    static int gauche(int p) { return p; }
    static int droite(int p) { return (p + 1) % N; }

    /** Renvoie true si le philosophe obtient ses deux fourchettes. */
    public synchronized boolean demander(int p) {
        if (!fileAttente.contains(p)) {
            fileAttente.add(p);
            System.out.println("Philosophe " + p + " attend. File = " + fileAttente);
        }
        // Fourchettes "réservées" par les philosophes arrivés avant p
        Set<Integer> reservees = new HashSet<>();
        for (int q : fileAttente) {
            if (q == p) break;
            reservees.add(gauche(q));
            reservees.add(droite(q));
        }
        boolean libres = !occupee[gauche(p)] && !occupee[droite(p)];
        boolean pasDePrioritaire = !reservees.contains(gauche(p)) && !reservees.contains(droite(p));
        if (libres && pasDePrioritaire) {
            occupee[gauche(p)] = true;
            occupee[droite(p)] = true;
            fileAttente.remove(Integer.valueOf(p));
            ordreService.add(p);
            System.out.println(">>> Philosophe " + p + " SERVI (fourchettes " + gauche(p) + " et "
                    + droite(p) + "). Fourchettes occupées = " + Arrays.toString(occupee));
            return true;
        }
        return false;
    }

    public synchronized void rendre(int p) {
        occupee[gauche(p)] = false;
        occupee[droite(p)] = false;
        System.out.println("<<< Philosophe " + p + " rend ses fourchettes.");
    }

    public synchronized void fin(int p) {
        termines.add(p);
        System.out.println("Philosophe " + p + " a terminé. Terminés : " + termines);
        if (termines.size() == N) {
            System.out.println("==============================================");
            System.out.println("Tous les philosophes ont fini de manger.");
            System.out.println("Ordre de service : " + ordreService);
            System.out.println("==============================================");
        }
    }

    public synchronized Map<String, Object> etat() {
        return Map.of("fourchettesOccupees", Arrays.toString(occupee),
                "fileAttente", List.copyOf(fileAttente),
                "ordreService", List.copyOf(ordreService),
                "termines", List.copyOf(termines));
    }
}
