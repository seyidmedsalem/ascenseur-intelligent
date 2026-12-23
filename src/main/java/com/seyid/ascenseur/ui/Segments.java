package com.seyid.ascenseur.ui;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Function;

/** Choix exclusif présenté sous forme de boutons accolés, utilisable au clavier. */
class Segments<T> extends JPanel {
    @SafeVarargs
    Segments(T actuel, Function<T, String> libelle, Consumer<T> action, T... choix) {
        super(new GridLayout(1, choix.length, 4, 0));
        setOpaque(false);
        ButtonGroup groupe = new ButtonGroup();
        for (T c : choix) {
            JToggleButton b = bouton(new JToggleButton(libelle.apply(c), c.equals(actuel)));
            b.addActionListener(e -> action.accept(c));
            groupe.add(b);
            add(b);
        }
    }

    static <B extends AbstractButton> B bouton(B b) {
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override public void paint(Graphics graphics, JComponent c) {
                Graphics2D g = Theme.lisser(graphics);
                ButtonModel m = b.getModel();
                g.setColor(m.isSelected() ? Theme.CYAN : m.isRollover() ? Theme.LIGNE : new Color(0x1A2247));
                g.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                if (b.isFocusOwner()) {
                    g.setColor(Theme.TEXTE);
                    g.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, 8, 8);
                }
                g.setColor(m.isSelected() ? Theme.FOND : Theme.TEXTE);
                g.setFont(b.getFont());
                Theme.centrer(g, b.getText(), c.getWidth() / 2.0, c.getHeight() / 2.0);
                g.dispose();
            }
        });
        b.setFont(Theme.police(Font.BOLD, 12));
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 6, 9, 6));
        b.setRolloverEnabled(true);
        return b;
    }
}
