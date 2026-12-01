package rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import library.GestionBibliotheque;
import library.Livre;

public class ServiceBibliothequeImpl extends UnicastRemoteObject
    implements ServiceBibliotheque {

  private static final long serialVersionUID = 1L;

  private final GestionBibliotheque gestion;

  public ServiceBibliothequeImpl(GestionBibliotheque gestion)
      throws RemoteException {
    super(5002);
    this.gestion = gestion;
  }

  @Override
  public List<Livre> listerLivres() throws RemoteException {
    return gestion.listerLivres();
  }

  @Override
  public List<Livre> rechercherParTheme(String theme)
      throws RemoteException, ThemeInvalideException {
    try {
      return gestion.rechercherParTheme(theme);
    } catch (IllegalArgumentException e) {
      throw new ThemeInvalideException(e.getMessage());
    }
  }
}
