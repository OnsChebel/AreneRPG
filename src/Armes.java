/** DECORATOR : on ajoute des bonus à l'arme sans modifier sa classe. */
interface Arme {
    int degats();
    String description();
}

class Epee implements Arme {
    public int degats() { return 20; }
    public String description() { return "Épée"; }
}

abstract class BonusArme implements Arme {
    protected final Arme arme;
    BonusArme(Arme arme) { this.arme = arme; }
    public int degats() { return arme.degats(); }
    public String description() { return arme.description(); }
}

class ArmeDeFeu extends BonusArme {
    ArmeDeFeu(Arme a) { super(a); }
    public int degats() { return super.degats() + 10; }
    public String description() { return super.description() + " + Feu"; }
}

class ArmeTranchante extends BonusArme {
    ArmeTranchante(Arme a) { super(a); }
    public int degats() { return super.degats() * 13 / 10; }
    public String description() { return super.description() + " + Tranchant"; }
}
