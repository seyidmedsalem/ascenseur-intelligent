package com.seyid.ascenseur.simulation;

import com.seyid.ascenseur.modele.Immeuble;
import com.seyid.ascenseur.modele.Passager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/** Un thread par cabine et un thread pour le trafic ; {@link #close()} les arrête tous proprement. */
public class Simulation implements AutoCloseable {
    /** Au-delà, le trafic automatique attend : l'immeuble est saturé. */
    private static final int ATTENTE_MAX = 60;

    private final Immeuble immeuble;
    private final Horloge horloge = new Horloge();
    private final AtomicInteger prochainId = new AtomicInteger();
    private final List<Thread> threads = new ArrayList<>();
    private volatile Trafic trafic = Trafic.MIXTE;
    /** Secondes simulées entre deux passagers. */
    private volatile double intervalle = 2.5;

    public Simulation(Immeuble immeuble) { this.immeuble = immeuble; }

    public void demarrer(boolean traficAutomatique) {
        if (!threads.isEmpty()) throw new IllegalStateException("Simulation déjà démarrée");
        for (int i = 0; i < immeuble.nbCabines(); i++) {
            int cabine = i;
            lancer("cabine-" + (i + 1), () -> {
                while (true) {
                    immeuble.attendreAppel(cabine);
                    horloge.attendreJusqua(horloge.maintenant() + 1);
                    immeuble.avancer(cabine, horloge.maintenant());
                }
            });
        }
        if (traficAutomatique) lancer("trafic", () -> {
            Random hasard = new Random();
            while (true) {
                horloge.attendreJusqua(horloge.maintenant() + intervalle);
                if (immeuble.etat().enAttente() < ATTENTE_MAX) {
                    immeuble.appeler(trafic.creer(prochainId.getAndIncrement(), immeuble.etages(), horloge.maintenant(), hasard));
                }
            }
        });
    }

    private interface Tache { void executer() throws InterruptedException; }

    private void lancer(String nom, Tache tache) {
        Thread t = new Thread(() -> {
            try {
                tache.executer();
            } catch (InterruptedException fin) {
                Thread.currentThread().interrupt(); // arrêt demandé par close()
            }
        }, nom);
        threads.add(t);
        t.start();
    }

    public void appeler(int depart, int destination) {
        immeuble.appeler(new Passager(prochainId.getAndIncrement(), depart, destination, horloge.maintenant()));
    }

    public Immeuble immeuble() { return immeuble; }
    public Horloge horloge() { return horloge; }
    public Trafic trafic() { return trafic; }
    public void changerTrafic(Trafic t) { trafic = t; }
    public double intervalle() { return intervalle; }
    public void changerIntervalle(double secondes) { intervalle = secondes; }

    @Override
    public void close() {
        threads.forEach(Thread::interrupt);
        for (Thread t : threads) {
            try {
                t.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        threads.clear();
    }
}
