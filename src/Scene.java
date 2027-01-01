import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.function.Consumer;
import javax.swing.*;

/** Dessin animé du combat. */
class Scene extends JPanel {
    Heros heros;
    Ennemi vague;
    Consumer<Monstre> clic = m -> {};
    private final Map<Object, Long> elans = new HashMap<>(), coups = new HashMap<>();
    private final Map<Object, Double> barres = new HashMap<>();
    private final Map<Monstre, Rectangle> zones = new HashMap<>();
    private final java.util.List<Texte> textes = new ArrayList<>();
    private record Texte(String s, Object cible, Color c, long debut) {}

    Scene() {
        setPreferredSize(new Dimension(760, 330));
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                zones.entrySet().stream().filter(z -> z.getValue().contains(e.getPoint()))
                        .findFirst().ifPresent(z -> clic.accept(z.getKey()));
            }
        });
        new javax.swing.Timer(30, e -> repaint()).start();
    }

    void elan(Object o) { elans.put(o, System.currentTimeMillis()); }

    void degats(Object cible, int delta) {
        long t = System.currentTimeMillis();
        if (delta < 0) coups.put(cible, t);
        textes.add(new Texte((delta > 0 ? "+" : "") + delta, cible,
                delta > 0 ? Color.GREEN : Color.YELLOW, t));
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), sol = h - 70;
        g.setPaint(new GradientPaint(0, 0, new Color(25, 20, 60), 0, h, new Color(120, 60, 90)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(60, 90, 60));
        g.fillRect(0, sol, w, h - sol);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        Map<Object, Point> places = new HashMap<>();
        zones.clear();
        personnage(g, heros, 110, sol, 1, new Color(70, 130, 220), heros.vie, Heros.VIE_MAX,
                "Héros - " + heros.etat.nom(), 1, places);
        java.util.List<Monstre> liste = vague.monstres();
        for (int i = 0; i < liste.size(); i++) {
            Monstre m = liste.get(i);
            long coup = System.currentTimeMillis() - coups.getOrDefault(m, 0L);
            if (!m.estVivant() && coup > 500) continue;
            Color c = m instanceof Dragon ? new Color(200, 50, 50)
                    : m instanceof Orc ? new Color(120, 140, 60) : new Color(80, 180, 90);
            double taille = m instanceof Dragon ? 1.5 : m instanceof Orc ? 1.2 : 0.85;
            int x = w - 110 - i * 160;
            personnage(g, m, x, sol, -1, c, m.vie(), m.vieMax(), m.nom(), taille, places);
            zones.put(m, new Rectangle(x - 60, sol - 180, 120, 190));
        }
        long t = System.currentTimeMillis();
        textes.removeIf(x -> t - x.debut() > 900);
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        for (Texte x : textes) {
            Point p = places.get(x.cible());
            if (p == null) continue;
            g.setColor(x.c());
            g.drawString(x.s(), p.x - 15, p.y - (int) (t - x.debut()) / 15);
        }
        g.dispose();
    }

    private void personnage(Graphics2D g, Object o, int x, int sol, int sens, Color c, int vie, int max,
                            String nom, double taille, Map<Object, Point> places) {
        long t = System.currentTimeMillis();
        long elan = t - elans.getOrDefault(o, 0L), coup = t - coups.getOrDefault(o, 0L);
        if (elan < 400) x += (int) (sens * 70 * Math.sin(Math.PI * elan / 400));
        if (coup < 300) { x += (int) (8 * Math.sin(coup / 15.0)); c = Color.WHITE; }
        int l = (int) (60 * taille), haut = (int) (80 * taille);
        int y = sol - haut + (int) (4 * Math.sin(t / 250.0 + x));   // respiration
        g.setColor(c);
        g.fillRoundRect(x - l / 2, y, l, haut, 25, 25);
        g.fillOval(x - l / 3, y - l / 2, l * 2 / 3, l * 2 / 3);
        g.setColor(Color.BLACK);
        g.fillOval(x + sens * 6 - 7, y - l / 4, 5, 6);
        g.fillOval(x + sens * 6 + 5, y - l / 4, 5, 6);
        if (o == heros) {
            g.setStroke(new BasicStroke(7));
            g.setColor(heros.arme.description().contains("Feu") ? Color.ORANGE : Color.LIGHT_GRAY);
            g.drawLine(x + 25, y + 45, x + 60, y + 5);
        }
        double affiche = barres.getOrDefault(o, (double) vie);
        affiche += (vie - affiche) * 0.15;
        barres.put(o, affiche);
        int by = y - l / 2 - 20;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x - 50, by, 100, 10);
        g.setColor(affiche > max / 3.0 ? Color.GREEN : Color.RED);
        g.fillRect(x - 50, by, (int) (100 * affiche / max), 10);
        g.setColor(Color.WHITE);
        g.drawString(nom + "  " + vie, x - 50, by - 5);
        places.put(o, new Point(x, by - 20));
    }
}
