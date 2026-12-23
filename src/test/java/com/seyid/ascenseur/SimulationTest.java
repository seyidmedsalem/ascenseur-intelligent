package com.seyid.ascenseur;

import com.seyid.ascenseur.modele.*;
import com.seyid.ascenseur.simulation.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(30)
class SimulationTest {

    @ParameterizedTest
    @EnumSource(Strategie.class)
    void tout_le_monde_arrive_a_destination(Strategie s) {
        for (Trafic trafic : Trafic.values()) for (int graine = 0; graine < 20; graine++) {
            Statistiques r = Comparatif.mesurer(s, trafic, 8, 3, 4, 200, .5, graine);
            assertEquals(200, r.transportes());
            assertTrue(r.attenteMax() < 600, "passager oublié : " + r.attenteMax() + " s");
        }
    }

    @Test
    void la_strategie_predictive_reduit_l_attente_en_trafic_mixte() {
        double predictive = 0, tour = 0, proche = 0;
        for (int graine = 0; graine < 10; graine++) {
            predictive += Comparatif.mesurer(Strategie.PREDICTIVE, Trafic.MIXTE, 8, 3, 4, 500, .4, graine).attenteMoyenne();
            tour += Comparatif.mesurer(Strategie.TOUR_DE_ROLE, Trafic.MIXTE, 8, 3, 4, 500, .4, graine).attenteMoyenne();
            proche += Comparatif.mesurer(Strategie.PLUS_PROCHE, Trafic.MIXTE, 8, 3, 4, 500, .4, graine).attenteMoyenne();
        }
        assertTrue(predictive < tour && predictive < proche, predictive + " / " + tour + " / " + proche);
    }

    @Test
    void appels_simultanes_depuis_plusieurs_threads_sans_perte() throws Exception {
        Simulation s = new Simulation(new Immeuble(8, 3, 4));
        try (s) {
            s.horloge().changerVitesse(2000);
            s.demarrer(false);
            Thread[] clients = new Thread[8];
            for (int i = 0; i < clients.length; i++) {
                int depart = i;
                clients[i] = new Thread(() -> { for (int k = 1; k <= 25; k++) s.appeler(depart, (depart + 1 + k % 7) % 8); });
                clients[i].start();
            }
            for (Thread c : clients) c.join();
            while (s.immeuble().etat().stats().transportes() < 200) Thread.sleep(5);
            assertEquals(0, s.immeuble().etat().enAttente());
        }
        Set<String> actifs = Thread.getAllStackTraces().keySet().stream().map(Thread::getName).collect(Collectors.toSet());
        assertTrue(actifs.stream().noneMatch(n -> n.startsWith("cabine-")), "threads encore actifs : " + actifs);
    }

    @Test
    void la_pause_fige_le_temps() throws Exception {
        Horloge h = new Horloge();
        h.mettreEnPause(true);
        double avant = h.maintenant();
        Thread.sleep(30);
        assertEquals(avant, h.maintenant());
    }

    @Test
    void refuse_un_etage_inexistant() {
        Immeuble i = new Immeuble(5, 1, 4);
        assertThrows(IllegalArgumentException.class, () -> i.appeler(new Passager(0, 0, 9, 0)));
    }
}
