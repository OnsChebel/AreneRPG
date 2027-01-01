import java.util.ArrayList;
import java.util.List;

/** COMPOSITE : un monstre seul et un groupe s'utilisent de la même façon. */
interface Ennemi {
    String nom();
    boolean estVivant();
    void subir(int degats);
    void attaquer(Heros heros);
    List<Monstre> monstres();
}

class Monstre implements Ennemi {   // feuille
    private final String nom;
    private final int vieMax, force;
    private final boolean empoisonne, etourdit;
    private int vie;

    Monstre(String nom, int vie, int force, boolean empoisonne, boolean etourdit) {
        this.nom = nom;
        this.vie = this.vieMax = vie;
        this.force = force;
        this.empoisonne = empoisonne;
        this.etourdit = etourdit;
    }

    public String nom() { return nom; }
    int vie() { return vie; }
    int vieMax() { return vieMax; }
    public boolean estVivant() { return vie > 0; }

    public void subir(int degats) {
        vie = Math.max(0, vie - degats);
        JournalCombat.getInstance().ecrire(nom + " perd " + degats + " PV" + (vie == 0 ? " et meurt." : "."));
    }

    public void attaquer(Heros h) {
        if (!estVivant()) return;
        JournalCombat.getInstance().ecrire(nom + " attaque !");
        h.subir(force);
        if (h.defend) return;   // la défense bloque les effets
        double hasard = Math.random();
        if (etourdit && hasard < 0.20) h.changerEtat(new EtatEtourdi());
        else if (empoisonne && hasard < 0.50) h.changerEtat(new EtatEmpoisonne());
    }

    public List<Monstre> monstres() { return List.of(this); }
}

class GroupeEnnemis implements Ennemi {   // composite
    private final String nom;
    private final List<Ennemi> membres = new ArrayList<>();

    GroupeEnnemis(String nom) { this.nom = nom; }
    GroupeEnnemis ajouter(Ennemi e) { membres.add(e); return this; }
    void retirer(Ennemi e) { membres.remove(e); }
    List<Ennemi> getEnfants() { return List.copyOf(membres); }

    public String nom() { return nom; }
    public boolean estVivant() { return membres.stream().anyMatch(Ennemi::estVivant); }

    /** Attaque de zone : 60 % par membre, 100 % s'il n'en reste qu'un. */
    public void subir(int degats) {
        List<Ennemi> vivants = membres.stream().filter(Ennemi::estVivant).toList();
        int part = vivants.size() == 1 ? degats : degats * 6 / 10;
        for (Ennemi e : vivants) e.subir(part);
    }

    public void attaquer(Heros h) {
        for (Ennemi e : membres) if (e.estVivant()) e.attaquer(h);
    }

    public List<Monstre> monstres() {
        return membres.stream().flatMap(e -> e.monstres().stream()).toList();
    }
}
