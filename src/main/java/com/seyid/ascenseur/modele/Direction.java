package com.seyid.ascenseur.modele;

public enum Direction {
    MONTE(1), DESCEND(-1), ARRET(0);

    public final int pas;

    Direction(int pas) { this.pas = pas; }

    public Direction opposee() {
        return this == MONTE ? DESCEND : this == DESCEND ? MONTE : ARRET;
    }

    public static Direction entre(int depart, int arrivee) {
        return arrivee > depart ? MONTE : arrivee < depart ? DESCEND : ARRET;
    }
}
