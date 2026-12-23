package com.seyid.ascenseur.simulation;

import com.seyid.ascenseur.modele.Passager;

import java.util.random.RandomGenerator;

/** Profil des déplacements : 80 % des trajets partent du rez-de-chaussée le matin, y vont le soir. */
public enum Trafic {
    MIXTE("Mixte"), MATIN("Matin"), SOIR("Soir");

    public final String libelle;

    Trafic(String libelle) { this.libelle = libelle; }

    public Passager creer(int id, int etages, double maintenant, RandomGenerator hasard) {
        int a = hasard.nextInt(etages);
        int b = (a + 1 + hasard.nextInt(etages - 1)) % etages; // toujours différent de a
        if (this != MIXTE && hasard.nextDouble() < .8) {
            int haut = 1 + hasard.nextInt(etages - 1);
            a = this == MATIN ? 0 : haut;
            b = this == MATIN ? haut : 0;
        }
        return new Passager(id, a, b, maintenant);
    }
}
