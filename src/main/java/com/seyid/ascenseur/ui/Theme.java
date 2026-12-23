package com.seyid.ascenseur.ui;

import java.awt.*;

final class Theme {
    static final Color FOND = new Color(0x080B12), PANNEAU = new Color(0x10162E), LIGNE = new Color(0x26305A);
    static final Color TEXTE = Color.WHITE, DISCRET = new Color(0xA3ABD0);
    static final Color CYAN = new Color(0x67E8F9), VERT = new Color(0x8FE3B0), OR = new Color(0xFFC15E), CORAIL = new Color(0xFF6F61);
    private static final Color[] CABINES = {CYAN, CORAIL, VERT, OR, new Color(0xA5B4FC)};

    private Theme() {}

    static Color cabine(int numero) { return CABINES[numero % CABINES.length]; }

    static Color transparent(Color c, int alpha) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha); }

    static Font police(int style, float taille) { return new Font(Font.SANS_SERIF, style, 1).deriveFont(taille); }

    static Graphics2D lisser(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    static void centrer(Graphics2D g, String s, double x, double y) {
        FontMetrics m = g.getFontMetrics();
        g.drawString(s, (float) (x - m.stringWidth(s) / 2.0), (float) (y + (m.getAscent() - m.getDescent()) / 2.0));
    }
}
