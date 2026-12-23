package com.seyid.ascenseur;

import com.seyid.ascenseur.modele.Immeuble;
import com.seyid.ascenseur.simulation.Comparatif;
import com.seyid.ascenseur.simulation.Simulation;
import com.seyid.ascenseur.ui.Fenetre;

import javax.swing.SwingUtilities;

public class Main {
    private static final String AIDE = """
            Options :
              --etages N      nombre d'étages, de 2 à 12 (8 par défaut)
              --cabines N     nombre de cabines, de 1 à 5 (3 par défaut)
              --capacite N    places par cabine, de 1 à 8 (4 par défaut)
              --comparer      compare les stratégies dans le terminal, sans interface""";

    public static void main(String[] args) {
        int etages = 8, cabines = 3, capacite = 4;
        boolean comparer = false;
        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--etages" -> etages = entier(args, ++i, 2, 12);
                    case "--cabines" -> cabines = entier(args, ++i, 1, 5);
                    case "--capacite" -> capacite = entier(args, ++i, 1, 8);
                    case "--comparer" -> comparer = true;
                    case "--help", "-h" -> { System.out.println(AIDE); return; }
                    default -> throw new IllegalArgumentException("Option inconnue : " + args[i]);
                }
            }
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage() + "\n\n" + AIDE);
            System.exit(1);
        }
        if (comparer) {
            Comparatif.afficher(etages, cabines, capacite);
            return;
        }
        Simulation simulation = new Simulation(new Immeuble(etages, cabines, capacite));
        SwingUtilities.invokeLater(() -> new Fenetre(simulation).setVisible(true));
        simulation.demarrer(true);
    }

    private static int entier(String[] args, int i, int min, int max) {
        String nom = args[i - 1];
        try {
            int n = Integer.parseInt(args[i]);
            if (n >= min && n <= max) return n;
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // message commun ci-dessous
        }
        throw new IllegalArgumentException(nom + " attend un nombre entre " + min + " et " + max);
    }
}
