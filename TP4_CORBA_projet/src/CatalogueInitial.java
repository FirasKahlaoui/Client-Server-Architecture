/** Les cinq livres L1 a L5 du catalogue initial (memes que TP1-TP3). */
public class CatalogueInitial {
    public static Bibliotheque creer() {
        Bibliotheque b = new Bibliotheque();
        b.ajouter(new Livre("L1", "Introduction a Java",        "Java"));
        b.ajouter(new Livre("L2", "Reseaux informatiques",      "Reseaux"));
        b.ajouter(new Livre("L3", "Programmation Java avancee", "Java"));
        b.ajouter(new Livre("L4", "Bases de donnees",           "Bases de donnees"));
        b.ajouter(new Livre("L5", "Systemes distribues",        "Systemes"));
        return b;
    }
}
