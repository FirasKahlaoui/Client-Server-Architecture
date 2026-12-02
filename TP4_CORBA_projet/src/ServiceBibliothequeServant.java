import BibliothequeApp.LivreInfo;
import BibliothequeApp.ServiceBibliothequePOA;
import BibliothequeApp.ThemeInvalide;
import java.util.List;

/** Servant CORBA : delegue a GestionBibliotheque, n'ouvre aucune socket. */
public class ServiceBibliothequeServant extends ServiceBibliothequePOA {
    private final GestionBibliotheque gestion;

    public ServiceBibliothequeServant(GestionBibliotheque gestion) { this.gestion = gestion; }

    @Override
    public LivreInfo[] listerLivres() {
        trace("listerLivres", null);
        return convertir(gestion.listerLivres());
    }

    @Override
    public LivreInfo[] rechercherParTheme(String theme) throws ThemeInvalide {
        trace("rechercherParTheme", theme);
        try {
            return convertir(gestion.rechercherParTheme(theme));
        } catch (IllegalArgumentException e) {
            throw new ThemeInvalide("Theme invalide : " + e.getMessage());
        }
    }

    private static LivreInfo[] convertir(List<Livre> livres) {
        LivreInfo[] tab = new LivreInfo[livres.size()];
        for (int i = 0; i < tab.length; i++) {
            tab[i] = new LivreInfo(livres.get(i).getIdentifiant(), livres.get(i).getTitre());
        }
        return tab;
    }

    private static void trace(String operation, String theme) {
        System.out.println("[serveur] operation=" + operation
                + (theme == null ? "" : " theme=\"" + theme + "\"")
                + " thread=" + Thread.currentThread().getName());
    }
}
