/** STATE : le comportement du héros dépend de son état courant. */
interface EtatHeros {
    String nom();
    default boolean peutAgir() { return true; }
    void finTour(Heros h);
}

class EtatNormal implements EtatHeros {
    public String nom() { return "Normal"; }
    public void finTour(Heros h) {}
}

class EtatEmpoisonne implements EtatHeros {
    private int tours = 3;
    public String nom() { return "Empoisonné"; }
    public void finTour(Heros h) {
        JournalCombat.getInstance().ecrire("Le poison agit.");
        h.subir(5);
        if (--tours == 0) h.changerEtat(new EtatNormal());
    }
}

class EtatEtourdi implements EtatHeros {
    public String nom() { return "Étourdi"; }
    @Override public boolean peutAgir() { return false; }
    public void finTour(Heros h) { h.changerEtat(new EtatNormal()); }
}

public class Heros {
    static final int VIE_MAX = 150;
    int vie = VIE_MAX;
    int potions = 3;
    boolean defend;
    EtatHeros etat = new EtatNormal();
    Arme arme = new Epee();

    void changerEtat(EtatHeros nouvel) {
        if (!nouvel.nom().equals(etat.nom()))
            JournalCombat.getInstance().ecrire("État du héros : " + nouvel.nom());
        etat = nouvel;
    }

    void subir(int degats) {
        if (defend) degats /= 2;
        vie = Math.max(0, vie - degats);
        JournalCombat.getInstance().ecrire("Le héros perd " + degats + " PV.");
    }

    void soigner(int points) { vie = Math.min(VIE_MAX, vie + points); }
}
