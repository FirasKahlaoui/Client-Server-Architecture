package rmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;
import library.Livre;

public class ClientBibliothequeRMI {

  private static final String HOTE_PAR_DEFAUT = "127.0.0.1";
  private static final int PORT_PAR_DEFAUT = 1099;
  private static final String NOM_SERVICE = "ServiceBibliotheque";

  public static void main(String[] args) {
    if (args.length > 2) {
      System.err.println("Usage: java rmi.ClientBibliothequeRMI [host] [port]");
      System.exit(1);
    }

    String hote = (args.length >= 1) ? args[0] : HOTE_PAR_DEFAUT;
    int port = PORT_PAR_DEFAUT;

    if (args.length == 2) {
      try {
        port = Integer.parseInt(args[1]);
        if (port < 1 || port > 65535) {
          throw new NumberFormatException("port out of range");
        }
      } catch (NumberFormatException e) {
        System.err.println("Invalid port number: " + args[1]);
        System.exit(1);
      }
    }

    boolean typesAffiches = false;

    try (Scanner scanner = new Scanner(System.in)) {
      Registry registry = LocateRegistry.getRegistry(hote, port);
      ServiceBibliotheque service = (ServiceBibliotheque) registry.lookup(NOM_SERVICE);

      System.out.print("Request (LISTE or RECHERCHE;theme): ");
      if (!scanner.hasNextLine()) {
        System.err.println("No request provided.");
        System.exit(1);
      }

      String ligne = scanner.nextLine();
      String[] parties = ligne.split(";", 2);
      String commande = parties[0].trim();

      List<Livre> liste;
      if ("LISTE".equals(commande) && parties.length == 1) {
        liste = service.listerLivres();
      } else if ("RECHERCHE".equals(commande)) {
        String theme = (parties.length == 2) ? parties[1] : null;
        liste = service.rechercherParTheme(theme);
      } else {
        System.out.println("ERR;REQUETE_INVALIDE");
        System.err.println("Invalid command: " + ligne);
        System.exit(1);
        return;
      }

      if (!typesAffiches) {
        System.out.println("Stub class: " + service.getClass().getName());
        System.out.println("List class: " + liste.getClass().getName());
        typesAffiches = true;
      }

      System.out.println(formaterReponse(liste));
    } catch (ThemeInvalideException e) {
      System.out.println("ERR;REQUETE_INVALIDE");
      System.err.println("Business error (invalid theme): " + e.getMessage());
      System.exit(2);
    } catch (NotBoundException e) {
      System.err.println(
          "Registry error: '" + NOM_SERVICE + "' is not bound on " + hote + ":" + port
              + " (" + e.getMessage() + ")");
      System.exit(3);
    } catch (RemoteException e) {
      System.err.println(
          "Communication error with " + hote + ":" + port + ": " + e.getMessage());
      System.exit(4);
    }
  }

  private static String formaterReponse(List<Livre> livres) {
    StringBuilder sb = new StringBuilder();
    sb.append("OK;").append(livres.size());
    for (Livre livre : livres) {
      sb.append(';')
          .append(livre.getIdentifiant())
          .append(':')
          .append(livre.getTitre());
    }
    return sb.toString();
  }
}
