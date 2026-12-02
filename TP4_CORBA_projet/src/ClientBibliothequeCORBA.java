import BibliothequeApp.LivreInfo;
import BibliothequeApp.ServiceBibliotheque;
import BibliothequeApp.ServiceBibliothequeHelper;
import BibliothequeApp.ThemeInvalide;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.omg.CORBA.ORB;
import org.omg.CORBA.SystemException;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.CosNaming.NamingContextPackage.NotFound;

/**
 * Usage :
 *   java ClientBibliothequeCORBA [-ORBInitialHost h -ORBInitialPort p] [--ior fichier]
 *        [--nom NomDansLeNommage] LISTE | RECHERCHE <theme> | RECHERCHE_NULL
 * Sans --ior : localisation par le service de nommage ; avec --ior : par l'IOR (sans orbd).
 */
public class ClientBibliothequeCORBA {
    public static void main(String[] args) {
        // Separer les options propres au client de celles destinees a l'ORB
        String iorFile = null, nom = "ServiceBibliotheque";
        List<String> orbArgs = new ArrayList<String>(), reste = new ArrayList<String>();
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--ior"))      iorFile = args[++i];
            else if (args[i].equals("--nom")) nom = args[++i];
            else if (args[i].startsWith("-ORB")) { orbArgs.add(args[i]); orbArgs.add(args[++i]); }
            else reste.add(args[i]);
        }
        if (reste.isEmpty()) { System.err.println("Commande manquante (LISTE | RECHERCHE <theme> | RECHERCHE_NULL)"); System.exit(2); }

        ORB orb = ORB.init(orbArgs.toArray(new String[0]), null);
        ServiceBibliotheque service;
        try {
            if (iorFile != null) {                                   // --- mode IOR
                String ior = new String(Files.readAllBytes(Paths.get(iorFile)), StandardCharsets.UTF_8).trim();
                service = ServiceBibliothequeHelper.narrow(orb.string_to_object(ior));
                System.out.println("[client] localisation par IOR (" + iorFile + ")");
            } else {                                                 // --- mode nommage
                NamingContextExt nc = NamingContextExtHelper.narrow(
                        orb.resolve_initial_references("NameService"));
                service = ServiceBibliothequeHelper.narrow(nc.resolve_str(nom));
                System.out.println("[client] localisation par le service de nommage (" + nom + ")");
            }
        } catch (NotFound e) {
            System.out.println("ERREUR_NOMMAGE;NotFound;nom absent du service de nommage : " + nom);
            return;
        } catch (SystemException e) {
            afficherSysteme("localisation", e);
            return;
        } catch (Exception e) {
            System.out.println("ERREUR_LOCALISATION;" + e);
            return;
        }

        String cmd = reste.get(0).toUpperCase();
        try {
            if (cmd.equals("LISTE")) {
                afficher(service.listerLivres());
            } else if (cmd.equals("RECHERCHE")) {
                String theme = reste.size() > 1 ? reste.get(1) : "";
                afficher(service.rechercherParTheme(theme));
            } else if (cmd.equals("RECHERCHE_NULL")) {
                afficher(service.rechercherParTheme(null));          // doit lever BAD_PARAM cote client
            } else {
                System.err.println("Commande inconnue : " + cmd);
            }
        } catch (ThemeInvalide e) {                                  // exception utilisateur (IDL)
            System.out.println("ERREUR_METIER;ThemeInvalide;" + e.raison);
        } catch (SystemException e) {                                // exception systeme (middleware)
            afficherSysteme("appel", e);
        }
    }

    private static void afficher(LivreInfo[] livres) {
        StringBuilder sb = new StringBuilder("OK;" + livres.length);
        for (LivreInfo l : livres) sb.append(';').append(l.identifiant).append(':').append(l.titre);
        System.out.println(sb);
    }

    private static void afficherSysteme(String etape, SystemException e) {
        System.out.println("ERREUR_SYSTEME;" + etape + ";" + e.getClass().getName()
                + ";completed=" + statut(e.completed));
    }

    private static String statut(org.omg.CORBA.CompletionStatus c) {
        switch (c.value()) {
            case org.omg.CORBA.CompletionStatus._COMPLETED_YES: return "COMPLETED_YES";
            case org.omg.CORBA.CompletionStatus._COMPLETED_NO:  return "COMPLETED_NO";
            default: return "COMPLETED_MAYBE";
        }
    }
}
