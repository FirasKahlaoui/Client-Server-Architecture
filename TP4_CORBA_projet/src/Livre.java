import java.io.Serializable;

/** Classe metier (reprise des TP precedents) : un livre de la bibliotheque. */
public class Livre implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String identifiant;
    private final String titre;
    private final String theme;

    public Livre(String identifiant, String titre, String theme) {
        this.identifiant = identifiant;
        this.titre = titre;
        this.theme = theme;
    }
    public String getIdentifiant() { return identifiant; }
    public String getTitre()       { return titre; }
    public String getTheme()       { return theme; }
}
