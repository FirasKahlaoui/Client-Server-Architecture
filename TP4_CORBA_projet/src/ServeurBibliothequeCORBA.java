import BibliothequeApp.ServiceBibliotheque;
import BibliothequeApp.ServiceBibliothequeHelper;
import java.io.FileWriter;
import java.io.PrintWriter;
import org.omg.CORBA.ORB;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

public class ServeurBibliothequeCORBA {
    public static void main(String[] args) {
        try {
            // 1. ORB (-ORBInitialHost / -ORBInitialPort sont lus dans args)
            ORB orb = ORB.init(args, null);

            // 2. POA racine + activation de son gestionnaire
            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            // 3. Une seule instance metier + servant, puis reference d'objet
            GestionBibliotheque gestion = new GestionBibliotheque(CatalogueInitial.creer());
            ServiceBibliothequeServant servant = new ServiceBibliothequeServant(gestion);
            org.omg.CORBA.Object ref = rootPOA.servant_to_reference(servant);
            ServiceBibliotheque service = ServiceBibliothequeHelper.narrow(ref);

            // 4. IOR sous forme de texte -> service.ior
            String ior = orb.object_to_string(service);
            try (PrintWriter pw = new PrintWriter(new FileWriter("service.ior"))) {
                pw.println(ior);
            }

            // 5. Enregistrement dans le service de nommage
            NamingContextExt nc = NamingContextExtHelper.narrow(
                    orb.resolve_initial_references("NameService"));
            NameComponent[] nom = nc.to_name("ServiceBibliotheque");
            nc.rebind(nom, service);

            System.out.println("[serveur] ServiceBibliotheque publie (nommage + service.ior)");
            System.out.println("[serveur] IOR = " + ior);

            // 6. Attente des requetes
            orb.run();
        } catch (Exception e) {
            System.err.println("[serveur] erreur : " + e);
            e.printStackTrace();
            System.exit(1);
        }
    }
}
