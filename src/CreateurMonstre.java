/** FACTORY METHOD : le créateur abstrait délègue le choix du produit à ses sous-classes. */
public abstract class CreateurMonstre {
    abstract Monstre creerMonstre();   // la méthode fabrique

    /** Code commun : il ne connaît que le type abstrait Monstre. */
    Monstre apparaitre() {
        Monstre m = creerMonstre();
        JournalCombat.getInstance().ecrire("Un " + m.nom() + " apparaît !");
        return m;
    }

    static Ennemi creerVague(int numero) {
        CreateurMonstre gobelin = new CreateurGobelin();
        GroupeEnnemis vague = new GroupeEnnemis("Vague " + numero);
        switch (numero) {
            case 1 -> vague.ajouter(gobelin.apparaitre()).ajouter(gobelin.apparaitre());
            case 2 -> vague.ajouter(new CreateurOrc().apparaitre()).ajouter(gobelin.apparaitre());
            default -> vague.ajouter(new CreateurDragon().apparaitre())
                    .ajouter(new GroupeEnnemis("Escorte").ajouter(gobelin.apparaitre()));
        }
        return vague;
    }
}

class CreateurGobelin extends CreateurMonstre {
    Monstre creerMonstre() { return new Gobelin(); }
}
class CreateurOrc extends CreateurMonstre {
    Monstre creerMonstre() { return new Orc(); }
}
class CreateurDragon extends CreateurMonstre {
    Monstre creerMonstre() { return new Dragon(); }
}

class Gobelin extends Monstre {
    Gobelin() { super("Gobelin", 30, 5, true, false); }
}
class Orc extends Monstre {
    Orc() { super("Orc", 55, 9, false, true); }
}
class Dragon extends Monstre {
    Dragon() { super("Dragon", 100, 14, true, true); }
}
