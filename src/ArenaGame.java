import java.awt.*;
import javax.swing.*;

/** Interface graphique et déroulement de la partie. */
public class ArenaGame extends JFrame {
    private final JournalCombat journal = JournalCombat.getInstance();
    private final JLabel infos = new JLabel();
    private final Scene scene = new Scene();
    private final JButton zone = new JButton("Attaquer tout le groupe");
    private boolean occupe;
    private final JButton defendre = new JButton("Défendre");
    private final JButton potion = new JButton();
    private final JButton passer = new JButton("Passer le tour");
    private Heros heros;
    private Ennemi vague;
    private int numero;

    ArenaGame() {
        super("Arène RPG");
        JTextArea texte = new JTextArea(8, 50);
        texte.setEditable(false);
        journal.setAfficheur(m -> {
            texte.append(m + "\n");
            texte.setCaretPosition(texte.getDocument().getLength());
        });

        infos.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel actions = new JPanel();
        actions.add(zone);
        actions.add(defendre);
        actions.add(potion);
        actions.add(passer);
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(actions, BorderLayout.NORTH);
        bas.add(new JScrollPane(texte));

        add(infos, BorderLayout.NORTH);
        add(scene);
        add(bas, BorderLayout.SOUTH);

        zone.addActionListener(e -> jouer(() -> vague.subir(heros.arme.degats())));
        scene.clic = m -> {
            if (!occupe && heros.etat.peutAgir() && m.estVivant()) jouer(() -> m.subir(heros.arme.degats()));
        };
        defendre.addActionListener(e -> jouer(() -> {
            heros.defend = true;
            journal.ecrire("Le héros se défend : dégâts réduits de moitié, ni poison ni étourdissement.");
        }));
        potion.addActionListener(e -> jouer(() -> {
            heros.potions--;
            heros.soigner(50);
            heros.changerEtat(new EtatNormal());
            journal.ecrire("Potion : +50 PV et état soigné.");
        }));
        passer.addActionListener(e -> jouer(() -> journal.ecrire("Le héros ne peut pas agir.")));

        nouvellePartie();
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void nouvellePartie() {
        heros = new Heros();
        numero = 1;
        vague = CreateurMonstre.creerVague(numero);
        journal.ecrire("--- Vague 1 ---");
        rafraichir();
    }

    /** Un tour animé : action du héros, effet de son état, puis riposte. */
    private void jouer(Runnable action) {
        occupe = true;
        rafraichir();
        scene.elan(heros);
        apres(200, () -> {
            appliquer(() -> { action.run(); heros.etat.finTour(heros); });
            apres(700, () -> {
                if (vague.estVivant() && heros.vie > 0) {
                    vague.monstres().stream().filter(Monstre::estVivant).forEach(scene::elan);
                    appliquer(() -> vague.attaquer(heros));
                }
                apres(700, () -> {
                    heros.defend = false;
                    occupe = false;
                    rafraichir();
                    if (heros.vie == 0) fin("Défaite...");
                    else if (!vague.estVivant()) vagueSuivante();
                });
            });
        });
    }

    /** Exécute une action et affiche les variations de PV. */
    private void appliquer(Runnable action) {
        int avant = heros.vie;
        var pv = vague.monstres().stream().map(Monstre::vie).toList();
        action.run();
        if (heros.vie != avant) scene.degats(heros, heros.vie - avant);
        var monstres = vague.monstres();
        for (int i = 0; i < monstres.size(); i++) {
            int delta = monstres.get(i).vie() - pv.get(i);
            if (delta != 0) scene.degats(monstres.get(i), delta);
        }
        rafraichir();
    }

    private void apres(int ms, Runnable suite) {
        javax.swing.Timer t = new javax.swing.Timer(ms, e -> suite.run());
        t.setRepeats(false);
        t.start();
    }

    private void vagueSuivante() {
        if (numero == 3) { fin("Victoire !"); return; }
        String[] choix = {"Feu (+10)", "Tranchant (+30 %)"};
        int c = JOptionPane.showOptionDialog(this, "Vague vaincue ! Choisis un bonus.", "Bonus",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choix, choix[0]);
        heros.arme = c == 1 ? new ArmeTranchante(heros.arme) : new ArmeDeFeu(heros.arme);
        heros.soigner(40);
        heros.changerEtat(new EtatNormal());
        vague = CreateurMonstre.creerVague(++numero);
        journal.ecrire("--- Vague " + numero + " ---");
        rafraichir();
    }

    private void fin(String message) {
        int r = JOptionPane.showConfirmDialog(this, message + " Rejouer ?", "Fin", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) nouvellePartie();
        else System.exit(0);
    }

    private void rafraichir() {
        infos.setText("Vague " + numero + "/3   |   État : " + heros.etat.nom() + "   |   "
                + heros.arme.description() + " (" + heros.arme.degats() + " dégâts)");
        scene.heros = heros;
        scene.vague = vague;
        boolean libre = heros.etat.peutAgir() && !occupe;
        zone.setEnabled(libre);
        defendre.setEnabled(libre);
        potion.setEnabled(libre && heros.potions > 0);
        potion.setText("Potion (" + heros.potions + ")");
        passer.setEnabled(!heros.etat.peutAgir() && !occupe);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ArenaGame().setVisible(true));
    }
}
