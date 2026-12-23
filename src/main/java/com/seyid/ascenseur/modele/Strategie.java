package com.seyid.ascenseur.modele;

import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Façon de choisir la cabine qui prendra un nouveau passager. */
public enum Strategie {
    TOUR_DE_ROLE("Tour de rôle") {
        @Override public Cabine choisir(Passager p, List<Cabine> cabines) {
            return cabines.get(Math.floorMod(p.id(), cabines.size()));
        }
    },
    PLUS_PROCHE("Plus proche") {
        @Override public Cabine choisir(Passager p, List<Cabine> cabines) {
            return minimum(cabines, c -> Math.abs(c.etage() - p.depart()));
        }
    },
    /** Simule la suite du trajet de chaque cabine et retient celle qui fait perdre le moins de temps à tous. */
    PREDICTIVE("Prédictive") {
        @Override public Cabine choisir(Passager p, List<Cabine> cabines) {
            return minimum(cabines, c -> {
                Cabine avec = c.copier();
                avec.attribuer(p);
                return tempsTotal(avec) - tempsTotal(c.copier());
            });
        }
    };

    public final String libelle;

    Strategie(String libelle) { this.libelle = libelle; }

    public abstract Cabine choisir(Passager p, List<Cabine> cabines);

    /** À égalité, la cabine la moins chargée est préférée. */
    private static Cabine minimum(List<Cabine> cabines, ToDoubleFunction<Cabine> cout) {
        return cabines.stream()
                .min(Comparator.comparingDouble(cout)
                        .thenComparingInt(c -> c.aBord().size() + c.enAttente().size()))
                .orElseThrow();
    }

    /** Somme des durées avant l'arrivée de chaque passager de la cabine (qui est consommée par le calcul). */
    private static double tempsTotal(Cabine c) {
        double total = 0;
        for (int t = 1; !c.auRepos(); t++) total += (double) t * c.avancer().descendus().size();
        return total;
    }
}
