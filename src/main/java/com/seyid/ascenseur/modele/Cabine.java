package com.seyid.ascenseur.modele;

import java.util.ArrayList;
import java.util.List;

/**
 * Une cabine et les passagers qui lui sont attribués. Elle suit l'algorithme LOOK : continuer dans le même sens
 * tant qu'il reste une demande, puis faire demi-tour. Classe sans thread ni verrou : {@link Immeuble} la protège.
 */
public class Cabine {
    /** Passagers montés et descendus pendant un pas. */
    public record Mouvement(List<Passager> montes, List<Passager> descendus) {}

    private final int numero;
    private final int capacite;
    private int etage;
    private Direction direction = Direction.ARRET;
    private boolean portesOuvertes;
    private final List<Passager> aBord = new ArrayList<>();
    private final List<Passager> enAttente = new ArrayList<>();

    public Cabine(int numero, int capacite, int etage) {
        if (capacite < 1) throw new IllegalArgumentException("La capacité doit être d'au moins 1");
        this.numero = numero;
        this.capacite = capacite;
        this.etage = etage;
    }

    /** Copie indépendante, utilisée pour prédire les trajets sans toucher à la vraie cabine. */
    public Cabine copier() {
        Cabine c = new Cabine(numero, capacite, etage);
        c.direction = direction;
        c.portesOuvertes = portesOuvertes;
        c.aBord.addAll(aBord);
        c.enAttente.addAll(enAttente);
        return c;
    }

    public void attribuer(Passager p) { enAttente.add(p); }

    /** Avance d'une seconde simulée : soit un arrêt pour l'échange de passagers, soit un étage. */
    public Mouvement avancer() {
        List<Passager> descendus = aBord.stream().filter(p -> p.destination() == etage).toList();
        aBord.removeAll(descendus);

        direction = prochaineDirection();
        List<Passager> montes = new ArrayList<>();
        for (Passager p : enAttente) {
            if (aBord.size() + montes.size() == capacite) break;
            if (p.depart() == etage && p.direction() == direction) montes.add(p);
        }
        enAttente.removeAll(montes);
        aBord.addAll(montes);

        portesOuvertes = !montes.isEmpty() || !descendus.isEmpty();
        if (!portesOuvertes) etage += direction.pas;
        return new Mouvement(montes, descendus);
    }

    private Direction prochaineDirection() {
        if (auRepos()) return Direction.ARRET;
        if (direction == Direction.ARRET) {
            Passager premier = enAttente.get(0);
            return premier.depart() == etage ? premier.direction() : Direction.entre(etage, premier.depart());
        }
        return demandeVers(direction) ? direction : direction.opposee();
    }

    /** Un passager qui attend ici et veut partir dans ce sens compte aussi : sinon il pourrait être oublié. */
    private boolean demandeVers(Direction d) {
        return aBord.stream().anyMatch(p -> Direction.entre(etage, p.destination()) == d)
                || enAttente.stream().anyMatch(p ->
                        (p.depart() == etage ? p.direction() : Direction.entre(etage, p.depart())) == d);
    }

    public boolean auRepos() { return aBord.isEmpty() && enAttente.isEmpty(); }
    public int numero() { return numero; }
    public int capacite() { return capacite; }
    public int etage() { return etage; }
    public Direction direction() { return direction; }
    public boolean portesOuvertes() { return portesOuvertes; }
    public List<Passager> aBord() { return List.copyOf(aBord); }
    public List<Passager> enAttente() { return List.copyOf(enAttente); }
}
