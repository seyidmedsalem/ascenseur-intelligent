package com.seyid.ascenseur.ui;

import com.seyid.ascenseur.modele.Immeuble;
import com.seyid.ascenseur.modele.Statistiques;
import com.seyid.ascenseur.modele.Strategie;
import com.seyid.ascenseur.simulation.Simulation;
import com.seyid.ascenseur.simulation.Trafic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Fenetre extends JFrame {
    private final Simulation simulation;
    private final VueImmeuble vue;
    private final JLabel transportes = valeur(Theme.CYAN), enAttente = valeur(Theme.CORAIL),
            attente = valeur(Theme.VERT), attenteMax = valeur(Theme.OR);
    private final Timer images;
    private double derniereImage;

    public Fenetre(Simulation simulation) {
        super("Ascenseur intelligent");
        this.simulation = simulation;
        Immeuble immeuble = simulation.immeuble();
        vue = new VueImmeuble(immeuble.etat(), simulation::appeler);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(vue, BorderLayout.CENTER);
        contenu.add(panneau(immeuble), BorderLayout.EAST);
        setContentPane(contenu);
        pack();
        setMinimumSize(new Dimension(getWidth() - 60, 560));
        setLocationRelativeTo(null);

        derniereImage = simulation.horloge().maintenant();
        images = new Timer(16, e -> rafraichir());
        images.start();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                images.stop();
                simulation.close(); // plus aucun thread actif : la JVM se termine d'elle-même
            }
        });
    }

    void rafraichir() {
        double maintenant = simulation.horloge().maintenant();
        Immeuble.Etat etat = simulation.immeuble().etat();
        vue.actualiser(etat, maintenant - derniereImage);
        derniereImage = maintenant;
        Statistiques s = etat.stats();
        transportes.setText(String.valueOf(s.transportes()));
        enAttente.setText(String.valueOf(etat.enAttente()));
        attente.setText(String.format("%.1f s", s.attenteMoyenne()));
        attenteMax.setText(String.format("%.0f s", s.attenteMax()));
    }

    private JPanel panneau(Immeuble immeuble) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.PANNEAU);
        p.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel titre = new JLabel("Ascenseur intelligent");
        titre.setFont(Theme.police(Font.BOLD, 21));
        titre.setForeground(Theme.TEXTE);
        p.add(titre, c);

        JPanel tuiles = new JPanel(new GridLayout(2, 2, 10, 10));
        tuiles.setOpaque(false);
        tuiles.add(tuile("Transportés", transportes));
        tuiles.add(tuile("En attente", enAttente));
        tuiles.add(tuile("Attente moyenne", attente));
        tuiles.add(tuile("Attente max", attenteMax));
        c.insets = new Insets(18, 0, 6, 0);
        p.add(tuiles, c);

        ajouter(p, c, "Répartition des appels", new Segments<>(immeuble.etat().strategie(), s -> s.libelle,
                immeuble::changerStrategie, Strategie.values()));
        ajouter(p, c, "Trafic", new Segments<>(simulation.trafic(), t -> t.libelle, simulation::changerTrafic, Trafic.values()));
        ajouter(p, c, "Affluence", new Segments<>(simulation.intervalle(), i -> i > 3 ? "Calme" : i > 2 ? "Normale" : "Forte",
                simulation::changerIntervalle, 5.0, 2.5, 1.5));
        ajouter(p, c, "Vitesse", new Segments<>(simulation.horloge().vitesse(), v -> "×" + v.intValue(),
                simulation.horloge()::changerVitesse, 1.0, 2.0, 5.0, 10.0));

        JButton pause = Segments.bouton(new JButton());
        Action basculer = new AbstractAction("Pause") {
            @Override public void actionPerformed(ActionEvent e) {
                boolean enPause = !simulation.horloge().enPause();
                simulation.horloge().mettreEnPause(enPause);
                putValue(NAME, enPause ? "Reprendre" : "Pause");
            }
        };
        pause.setAction(basculer);
        p.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('p'), "pause");
        p.getActionMap().put("pause", basculer);
        c.insets = new Insets(20, 0, 0, 0);
        p.add(pause, c);

        JLabel aide = new JLabel("<html><body style='width:235px'>Cliquez sur un étage de départ, puis sur un étage "
                + "d'arrivée pour appeler un ascenseur. Touche P : pause.</body></html>");
        aide.setFont(Theme.police(Font.PLAIN, 12));
        aide.setForeground(Theme.DISCRET);
        c.insets = new Insets(16, 0, 0, 0);
        c.weighty = 1;
        c.anchor = GridBagConstraints.NORTH;
        p.add(aide, c);
        return p;
    }

    private static void ajouter(JPanel p, GridBagConstraints c, String nom, JComponent champ) {
        JLabel l = new JLabel(nom);
        l.setFont(Theme.police(Font.PLAIN, 13));
        l.setForeground(Theme.DISCRET);
        l.setLabelFor(champ);
        c.insets = new Insets(12, 0, 6, 0);
        p.add(l, c);
        c.insets = new Insets(0, 0, 0, 0);
        p.add(champ, c);
    }

    private static JLabel valeur(Color couleur) {
        JLabel l = new JLabel("0");
        l.setFont(Theme.police(Font.BOLD, 25));
        l.setForeground(couleur);
        return l;
    }

    private static JPanel tuile(String nom, JLabel valeur) {
        JPanel t = new JPanel(new BorderLayout(0, 2)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = Theme.lisser(graphics);
                g.setColor(new Color(0x1A2247));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g.dispose();
            }
        };
        t.setOpaque(false);
        t.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel l = new JLabel(nom);
        l.setFont(Theme.police(Font.PLAIN, 12));
        l.setForeground(Theme.DISCRET);
        t.add(valeur, BorderLayout.CENTER);
        t.add(l, BorderLayout.SOUTH);
        return t;
    }
}
