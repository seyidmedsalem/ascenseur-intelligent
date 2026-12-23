package com.seyid.ascenseur.simulation;

import com.seyid.ascenseur.modele.Immeuble;
import com.seyid.ascenseur.modele.Statistiques;
import com.seyid.ascenseur.modele.Strategie;

import java.util.Random;

/** Compare les stratégies sur un trafic strictement identique, sans thread : le résultat est reproductible. */
public final class Comparatif {
    private Comparatif() {}

    public static Statistiques mesurer(Strategie s, Trafic trafic, int etages, int cabines, int capacite,
                                       int passagers, double parSeconde, long graine) {
        Immeuble immeuble = new Immeuble(etages, cabines, capacite);
        immeuble.changerStrategie(s);
        Random hasard = new Random(graine);
        int crees = 0;
        for (int t = 0; immeuble.etat().stats().transportes() < passagers; t++) {
            if (crees < passagers && hasard.nextDouble() < parSeconde) {
                immeuble.appeler(trafic.creer(crees++, etages, t, hasard));
            }
            for (int c = 0; c < cabines; c++) immeuble.avancer(c, t + 1);
        }
        return immeuble.etat().stats();
    }

    public static void afficher(int etages, int cabines, int capacite) {
        int passagers = 5000;
        double parSeconde = .4;
        System.out.printf("%d étages, %d cabines de %d places, %d passagers (%.1f par seconde)%n%n",
                etages, cabines, capacite, passagers, parSeconde);
        System.out.printf("%-8s %-14s %16s %12s %14s%n", "Trafic", "Stratégie", "Attente moyenne", "Attente max", "Trajet complet");
        for (Trafic trafic : Trafic.values()) {
            for (Strategie s : Strategie.values()) {
                Statistiques r = mesurer(s, trafic, etages, cabines, capacite, passagers, parSeconde, 42);
                System.out.printf("%-8s %-14s %14.1f s %10.0f s %12.1f s%n", trafic.libelle, s.libelle,
                        r.attenteMoyenne(), r.attenteMax(), r.totalMoyen());
            }
        }
    }
}
