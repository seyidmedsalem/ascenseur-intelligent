package com.seyid.ascenseur.modele;

/** Durées en secondes simulées ; l'attente va de l'appel à la montée, le total de l'appel à l'arrivée. */
public record Statistiques(int montes, int transportes, double sommeAttente, double attenteMax, double sommeTotal) {
    public static final Statistiques VIDE = new Statistiques(0, 0, 0, 0, 0);

    Statistiques montee(double attente) {
        return new Statistiques(montes + 1, transportes, sommeAttente + attente, Math.max(attenteMax, attente), sommeTotal);
    }
    Statistiques arrivee(double total) {
        return new Statistiques(montes, transportes + 1, sommeAttente, attenteMax, sommeTotal + total);
    }
    public double attenteMoyenne() { return montes == 0 ? 0 : sommeAttente / montes; }
    public double totalMoyen() { return transportes == 0 ? 0 : sommeTotal / transportes; }
}
