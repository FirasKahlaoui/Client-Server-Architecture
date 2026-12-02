import java.util.ArrayList;
import java.util.List;

/**
 * Logique metier reutilisee telle quelle depuis les TP precedents.
 * Regles : theme compare entier, sans casse, espaces de debut/fin ignores ;
 * theme vide ou null -> IllegalArgumentException ; liste vide si aucun resultat.
 */
public class GestionBibliotheque {
    private final Bibliotheque bibliotheque;

    public GestionBibliotheque(Bibliotheque bibliotheque) { this.bibliotheque = bibliotheque; }

    public List<Livre> listerLivres() {
        return new ArrayList<Livre>(bibliotheque.getLivres());
    }

    public List<Livre> rechercherParTheme(String theme) {
        if (theme == null || theme.trim().isEmpty()) {          // Java 8 : pas de isBlank()
            throw new IllegalArgumentException("theme vide");
        }
        String t = theme.trim();
        List<Livre> res = new ArrayList<Livre>();
        for (Livre l : bibliotheque.getLivres()) {
            if (l.getTheme().equalsIgnoreCase(t)) res.add(l);
        }
        return res;
    }
}
