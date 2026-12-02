# TP4 — CORBA (IDL, ORB, service de nommage) — Notice d'exécution

Pré-requis : **JDK 8** (`idlj`, `orbd`, `org.omg.*` ont disparu du JDK depuis Java 11).
Sous Ubuntu : `sudo apt install openjdk-8-jdk-headless`. Si votre JDK par défaut est plus récent,
placez le JDK 8 en tête du `PATH` et videz `JAVA_TOOL_OPTIONS` s'il contient des options inconnues de Java 8.

## Arborescence
    idl/Bibliotheque.idl            contrat IDL
    src/                            classes métier + servant + serveur + client
    gen/                            classes générées par idlj (ne pas modifier)
    run_tests.sh                    lance orbd + serveur + 12 essais + arrêt (journaux dans logs/)
    run_reseau_test.sh              montre l'hôte/port contenus dans l'IOR (avec/sans ORBServerHost)

## 1. Compilation
    idlj -fall -td gen idl/Bibliotheque.idl
    mkdir -p classes
    javac -source 8 -target 8 -d classes gen/BibliothequeApp/*.java src/*.java

## 2. Lancement (trois consoles, dans le dossier `run/`)
    orbd -ORBInitialPort 1050 -ORBInitialHost localhost
    java -cp ../classes ServeurBibliothequeCORBA -ORBInitialPort 1050 -ORBInitialHost localhost
    java -cp ../classes ClientBibliothequeCORBA -ORBInitialHost localhost -ORBInitialPort 1050 LISTE

Le serveur écrit `service.ior` dans le dossier courant.

## 3. Commandes du client
    LISTE                      | RECHERCHE <theme> | RECHERCHE "" (theme vide) | RECHERCHE_NULL
    --ior service.ior          localisation par l'IOR (sans orbd)
    --nom <nom>                nom à résoudre dans le service de nommage (défaut ServiceBibliotheque)

## 4. Deux postes
Poste A (serveur) : `orbd ...` puis
    java -Dcom.sun.CORBA.ORBServerHost=<adresse de A> ServeurBibliothequeCORBA -ORBInitialPort 1050 -ORBInitialHost localhost
Poste B (client) :
    java ClientBibliothequeCORBA -ORBInitialHost <adresse de A> -ORBInitialPort 1050 LISTE
    java ClientBibliothequeCORBA --ior service.ior LISTE      (service.ior copié depuis A)
Ouvrir (avec l'enseignant) le port 1050 et le port de l'objet ; ce dernier peut être fixé avec `-ORBServerPort`.
