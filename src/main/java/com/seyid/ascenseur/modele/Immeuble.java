package com.seyid.ascenseur.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * État partagé entre les threads. Un seul verrou protège tout : les cabines, le trafic et l'interface
 * ne voient jamais un état à moitié modifié.
 */
public class Immeuble {
    /** Photo immuable, que l'interface peut lire sans verrou. */
    public record Etat(int etages, Strategie strategie, List<EtatCabine> cabines, Statistiques stats) {
        public int enAttente() { return cabines.stream().mapToInt(c -> c.enAttente().size()).sum(); }
    }
    public record EtatCabine(int numero, int capacite, int etage, Direction direction, boolean portesOuvertes,
                             List<Passager> aBord, List<Passager> enAttente) {}

    private final ReentrantLock verrou = new ReentrantLock();
    private final Condition nouvelAppel = verrou.newCondition();
    private final int etages;
    private final List<Cabine> cabines = new ArrayList<>();
    private Strategie strategie = Strategie.PREDICTIVE;
    private Statistiques stats = Statistiques.VIDE;

    public Immeuble(int etages, int nbCabines, int capacite) {
        if (etages < 2) throw new IllegalArgumentException("Il faut au moins 2 étages");
        if (nbCabines < 1) throw new IllegalArgumentException("Il faut au moins une cabine");
        this.etages = etages;
        for (int i = 0; i < nbCabines; i++) cabines.add(new Cabine(i, capacite, 0));
    }

    public int etages() { return etages; }
    public int nbCabines() { return cabines.size(); }

    public void appeler(Passager p) {
        if (p.depart() < 0 || p.depart() >= etages || p.destination() < 0 || p.destination() >= etages) {
            throw new IllegalArgumentException("Étage inexistant : " + p);
        }
        verrou.lock();
        try {
            strategie.choisir(p, cabines).attribuer(p);
            nouvelAppel.signalAll();
        } finally {
            verrou.unlock();
        }
    }

    /** Endort le thread d'une cabine tant qu'elle n'a rien à faire, sans consommer de processeur. */
    public void attendreAppel(int cabine) throws InterruptedException {
        verrou.lockInterruptibly();
        try {
            while (cabines.get(cabine).auRepos()) nouvelAppel.await();
        } finally {
            verrou.unlock();
        }
    }

    public void avancer(int cabine, double maintenant) {
        verrou.lock();
        try {
            Cabine c = cabines.get(cabine);
            Cabine.Mouvement m = c.avancer();
            for (Passager p : m.montes()) stats = stats.montee(maintenant - p.creeA());
            for (Passager p : m.descendus()) stats = stats.arrivee(maintenant - p.creeA());
        } finally {
            verrou.unlock();
        }
    }

    /** Les statistiques repartent de zéro pour que les stratégies soient comparables. */
    public void changerStrategie(Strategie s) {
        verrou.lock();
        try {
            if (s == strategie) return;
            strategie = s;
            stats = Statistiques.VIDE;
        } finally {
            verrou.unlock();
        }
    }

    public Etat etat() {
        verrou.lock();
        try {
            return new Etat(etages, strategie, cabines.stream().map(c -> new EtatCabine(c.numero(), c.capacite(),
                    c.etage(), c.direction(), c.portesOuvertes(), c.aBord(), c.enAttente())).toList(), stats);
        } finally {
            verrou.unlock();
        }
    }
}
