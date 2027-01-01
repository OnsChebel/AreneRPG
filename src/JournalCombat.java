import java.util.function.Consumer;

/** SINGLETON : un seul journal pour toute la partie. */
public class JournalCombat {
    private static JournalCombat instance;
    private Consumer<String> afficheur = System.out::println;

    private JournalCombat() {}

    public static JournalCombat getInstance() {
        if (instance == null) instance = new JournalCombat();
        return instance;
    }

    public void setAfficheur(Consumer<String> a) { afficheur = a; }
    public void ecrire(String message) { afficheur.accept(message); }
}
