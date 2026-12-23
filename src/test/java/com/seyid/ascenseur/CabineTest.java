package com.seyid.ascenseur;

import com.seyid.ascenseur.modele.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CabineTest {
    private static Passager p(int id, int depart, int destination) { return new Passager(id, depart, destination, 0); }

    private static List<Integer> ordreArrivee(Cabine c) {
        List<Integer> ordre = new ArrayList<>();
        for (int t = 0; !c.auRepos(); t++) {
            assertTrue(t < 500, "la cabine ne termine jamais");
            c.avancer().descendus().forEach(x -> ordre.add(x.id()));
            assertTrue(c.aBord().size() <= c.capacite());
        }
        return ordre;
    }

    @Test
    void un_passager_en_sens_inverse_ne_bloque_pas_la_file() {
        Cabine c = new Cabine(0, 4, 2);
        c.attribuer(p(1, 2, 5));
        c.attribuer(p(2, 2, 0)); // veut descendre, placé au milieu de la file
        c.attribuer(p(3, 2, 4));
        c.avancer();
        assertEquals(List.of(1, 3), c.aBord().stream().map(Passager::id).toList());
        assertEquals(List.of(3, 1, 2), ordreArrivee(c));
    }

    @Test
    void respecte_la_capacite_et_revient_chercher_les_autres() {
        Cabine c = new Cabine(0, 2, 0);
        for (int i = 0; i < 5; i++) c.attribuer(p(i, 0, 3));
        assertEquals(List.of(0, 1, 2, 3, 4), ordreArrivee(c));
    }

    @Test
    void prend_au_passage_ceux_qui_vont_dans_le_meme_sens() {
        Cabine c = new Cabine(0, 4, 0);
        c.attribuer(p(1, 0, 5));
        c.attribuer(p(2, 2, 3));
        c.attribuer(p(3, 2, 0));
        assertEquals(List.of(2, 1, 3), ordreArrivee(c));
    }

    @Test
    void reste_immobile_sans_demande() {
        Cabine c = new Cabine(0, 4, 3);
        c.avancer();
        assertEquals(3, c.etage());
        assertEquals(Direction.ARRET, c.direction());
    }
}
