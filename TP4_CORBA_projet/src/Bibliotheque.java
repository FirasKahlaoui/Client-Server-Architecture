import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Classe metier : collection de livres (Java 8 : pas de List.of). */
public class Bibliotheque {
    private final List<Livre> livres = new ArrayList<Livre>();

    public void ajouter(Livre l) { livres.add(l); }

    public List<Livre> getLivres() { return Collections.unmodifiableList(livres); }
}
