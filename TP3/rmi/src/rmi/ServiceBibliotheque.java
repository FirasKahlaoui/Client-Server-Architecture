package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import library.Livre;

public interface ServiceBibliotheque extends Remote {

  List<Livre> listerLivres() throws RemoteException;

  List<Livre> rechercherParTheme(String theme)
      throws RemoteException, ThemeInvalideException;
}
