package com.seyid.ascenseur.ui;

import com.seyid.ascenseur.modele.Direction;
import com.seyid.ascenseur.modele.Immeuble.Etat;
import com.seyid.ascenseur.modele.Immeuble.EtatCabine;
import com.seyid.ascenseur.modele.Passager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Dessine l'immeuble. Un clic sur l'étage de départ puis sur celui d'arrivée appelle un ascenseur. */
class VueImmeuble extends JComponent {
    private static final int MARGE = 24, LARGEUR_ETAGE = 52, LARGEUR_GAINE = 92;

    private Etat etat;
    private double[] positions, portes;
    private int survol = -1, depart = -1;

    VueImmeuble(Etat initial, BiConsumer<Integer, Integer> appel) {
        etat = initial;
        positions = etat.cabines().stream().mapToDouble(EtatCabine::etage).toArray();
        portes = new double[positions.length];
        setPreferredSize(new Dimension(300 + LARGEUR_GAINE * positions.length, 620));
        setToolTipText("Cliquez sur un étage de départ, puis sur un étage d'arrivée");
        MouseAdapter souris = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { survol = etageA(e.getY()); }
            @Override public void mouseExited(MouseEvent e) { survol = -1; }
            @Override public void mousePressed(MouseEvent e) {
                int etage = etageA(e.getY());
                if (etage < 0) return;
                if (depart < 0) depart = etage;
                else {
                    if (etage != depart) appel.accept(depart, etage);
                    depart = -1;
                }
            }
        };
        addMouseListener(souris);
        addMouseMotionListener(souris);
    }

    /** @param pas fraction de seconde simulée écoulée depuis la dernière image */
    void actualiser(Etat nouveau, double pas) {
        etat = nouveau;
        for (int i = 0; i < positions.length; i++) {
            EtatCabine c = etat.cabines().get(i);
            positions[i] = approcher(positions[i], c.etage(), pas * 1.05);
            boolean arrivee = Math.abs(positions[i] - c.etage()) < .02;
            portes[i] = approcher(portes[i], c.portesOuvertes() && arrivee ? 1 : 0, pas * 4);
        }
        repaint();
    }

    private static double approcher(double valeur, double cible, double max) {
        return valeur + Math.max(-max, Math.min(max, cible - valeur));
    }

    private double hauteurEtage() { return (getHeight() - 2.0 * MARGE) / etat.etages(); }
    private double haut(double etage) { return getHeight() - MARGE - (etage + 1) * hauteurEtage(); }
    private int etageA(int y) {
        double e = (getHeight() - MARGE - y) / hauteurEtage();
        return e < 0 || e >= etat.etages() ? -1 : (int) e;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.lisser(graphics);
        double h = hauteurEtage();
        int xGaines = getWidth() - MARGE - LARGEUR_GAINE * positions.length;
        g.setPaint(new GradientPaint(0, 0, Theme.FOND, getWidth(), getHeight(), new Color(0x18204C)));
        g.fillRect(0, 0, getWidth(), getHeight());

        for (int e = 0; e < etat.etages(); e++) {
            double y = haut(e);
            if (e == depart || e == survol) {
                g.setColor(Theme.transparent(e == depart ? Theme.OR : Color.WHITE, e == depart ? 45 : 14));
                g.fill(new Rectangle2D.Double(MARGE, y, getWidth() - 2 * MARGE, h));
            }
            g.setColor(Theme.LIGNE);
            g.draw(new Line2D.Double(MARGE, y + h, getWidth() - MARGE, y + h));
            g.setFont(Theme.police(Font.BOLD, 17));
            g.setColor(e == depart ? Theme.OR : Theme.TEXTE);
            Theme.centrer(g, e == 0 ? "RDC" : String.valueOf(e), MARGE + LARGEUR_ETAGE / 2.0 - 2, y + h / 2);
            dessinerFile(g, e, MARGE + LARGEUR_ETAGE, xGaines - 14, y + h / 2);
        }
        for (EtatCabine c : etat.cabines()) dessinerCabine(g, c, xGaines + c.numero() * LARGEUR_GAINE, h);
        g.dispose();
    }

    private void dessinerFile(Graphics2D g, int etage, int x0, int x1, double y) {
        List<Passager> file = new ArrayList<>();
        List<Color> couleurs = new ArrayList<>();
        for (EtatCabine c : etat.cabines()) for (Passager p : c.enAttente()) if (p.depart() == etage) {
            file.add(p);
            couleurs.add(Theme.cabine(c.numero()));
        }
        int places = Math.max(1, (x1 - x0) / 32);
        int visibles = file.size() > places ? places - 1 : file.size();
        for (int i = 0; i < visibles; i++) dessinerPassager(g, file.get(i), couleurs.get(i), x1 - 15 - i * 32, y, 13);
        if (visibles < file.size()) {
            g.setColor(Theme.DISCRET);
            g.setFont(Theme.police(Font.BOLD, 13));
            Theme.centrer(g, "+" + (file.size() - visibles), x1 - 15 - visibles * 32, y);
        }
    }

    /** Le chiffre est la destination ; la couleur, celle de la cabine attribuée. */
    private void dessinerPassager(Graphics2D g, Passager p, Color couleur, double x, double y, double r) {
        g.setColor(couleur);
        g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
        g.setColor(Theme.FOND);
        g.setFont(Theme.police(Font.BOLD, (float) (p.destination() == 0 ? r * .85 : r * 1.05)));
        Theme.centrer(g, p.destination() == 0 ? "R" : String.valueOf(p.destination()), x, y);
    }

    private void dessinerCabine(Graphics2D g, EtatCabine c, int x, double h) {
        Color couleur = Theme.cabine(c.numero());
        double centre = x + LARGEUR_GAINE / 2.0;
        g.setColor(Theme.transparent(Theme.FOND, 170));
        g.fill(new RoundRectangle2D.Double(x + 5, MARGE, LARGEUR_GAINE - 10, getHeight() - 2.0 * MARGE, 12, 12));
        g.setColor(Theme.LIGNE);
        g.draw(new RoundRectangle2D.Double(x + 5, MARGE, LARGEUR_GAINE - 10, getHeight() - 2.0 * MARGE, 12, 12));

        double y = haut(positions[c.numero()]) + 4, hc = h - 8, l = LARGEUR_GAINE - 22, gauche = x + 11;
        g.setColor(Theme.transparent(couleur, 90));
        g.draw(new Line2D.Double(centre, MARGE + 2, centre, y));
        RoundRectangle2D cabine = new RoundRectangle2D.Double(gauche, y, l, hc, 10, 10);
        g.setColor(new Color(0x1C2550));
        g.fill(cabine);

        Shape ancien = g.getClip();
        g.clip(cabine);
        int colonnes = Math.max(2, (int) Math.ceil(c.capacite() / 2.0));
        double espace = l / colonnes, r = Math.min(11, Math.min(espace / 2 - 2, hc / 4 - 3));
        for (int i = 0; i < c.aBord().size(); i++) {
            dessinerPassager(g, c.aBord().get(i), couleur, gauche + espace * (i % colonnes + .5),
                    y + hc * (i / colonnes == 0 ? .3 : .72), r);
        }
        // Les portes vitrées s'écartent pendant l'échange de passagers
        double vantail = l / 2 * (1 - portes[c.numero()] * .85);
        g.setColor(Theme.transparent(couleur, 38));
        g.fill(new Rectangle2D.Double(gauche, y, vantail, hc));
        g.fill(new Rectangle2D.Double(gauche + l - vantail, y, vantail, hc));
        g.setColor(Theme.transparent(couleur, 130));
        g.draw(new Line2D.Double(gauche + vantail, y, gauche + vantail, y + hc));
        g.draw(new Line2D.Double(gauche + l - vantail, y, gauche + l - vantail, y + hc));
        g.setClip(ancien);
        g.setStroke(new BasicStroke(2));
        g.setColor(couleur);
        g.draw(cabine);
        g.setStroke(new BasicStroke(1));

        if (c.direction() != Direction.ARRET) {
            int sens = c.direction().pas;
            double yf = sens > 0 ? MARGE - 5 : MARGE - 15;
            Path2D fleche = new Path2D.Double();
            fleche.moveTo(centre - 7, yf);
            fleche.lineTo(centre + 7, yf);
            fleche.lineTo(centre, yf - 10 * sens);
            fleche.closePath();
            g.fill(fleche);
        }
    }
}
