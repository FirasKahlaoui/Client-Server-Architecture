package rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import library.Bibliotheque;
import library.GestionBibliotheque;

public class ServeurBibliothequeRMI {

  private static final int PORT_REGISTRE = 1099;
  private static final String NOM_SERVICE = "ServiceBibliotheque";

  private static Registry registre;

  public static void main(String[] args) {
    try {
      GestionBibliotheque gestion = new GestionBibliotheque(Bibliotheque.catalogueInitial());
      ServiceBibliothequeImpl service = new ServiceBibliothequeImpl(gestion);

      registre = LocateRegistry.createRegistry(PORT_REGISTRE);
      registre.rebind(NOM_SERVICE, service);

      System.out.println(
          "RMI server started: \""
              + NOM_SERVICE
              + "\" bound on registry port "
              + PORT_REGISTRE
              + " (export port 5002).");
    } catch (RemoteException e) {
      System.err.println("Failed to start RMI server: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
