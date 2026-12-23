package com.seyid.ascenseur.simulation;

/** Temps simulé, que l'on peut accélérer ou mettre en pause pendant que les threads tournent. */
public class Horloge {
    private double ecoule;
    private long dernier = System.nanoTime();
    private double vitesse = 1;
    private boolean pause;

    public synchronized double maintenant() {
        long n = System.nanoTime();
        if (!pause) ecoule += (n - dernier) / 1e9 * vitesse;
        dernier = n;
        return ecoule;
    }

    public synchronized void changerVitesse(double v) {
        if (v <= 0) throw new IllegalArgumentException("La vitesse doit être positive");
        maintenant(); // solde le temps écoulé à l'ancienne vitesse
        vitesse = v;
        notifyAll();
    }

    public synchronized void mettreEnPause(boolean p) {
        maintenant();
        pause = p;
        notifyAll();
    }

    public synchronized boolean enPause() { return pause; }
    public synchronized double vitesse() { return vitesse; }

    /** Dort jusqu'à l'instant simulé voulu, en tenant compte des pauses et changements de vitesse. */
    public synchronized void attendreJusqua(double instant) throws InterruptedException {
        double reste;
        while ((reste = instant - maintenant()) > 0) {
            if (pause) wait();
            else wait(Math.max(1, (long) (reste / vitesse * 1000)));
        }
    }
}
