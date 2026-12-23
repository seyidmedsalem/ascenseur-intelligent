package com.seyid.ascenseur.modele;

/** @param creeA instant de l'appel, en secondes simulées */
public record Passager(int id, int depart, int destination, double creeA) {
    public Passager {
        if (depart == destination) throw new IllegalArgumentException("Le départ et la destination sont identiques");
    }

    public Direction direction() { return Direction.entre(depart, destination); }
}
