# TP3 — Invocation distante : ONC RPC et Java RMI

Notice d'exécution pour le TP3 du cours **Architecture Client-Serveur et Programmation Middleware** : service de consultation du catalogue de la bibliothèque (`L1` à `L5`) exposé successivement en **ONC RPC (C / TI-RPC)** puis en **Java RMI**.

## Arborescence du projet

```text
tp3/
├── README.md
├── rpc/
│   ├── bibliotheque.x
│   ├── Makefile.bibliotheque
│   ├── bibliotheque.h
│   ├── bibliotheque_xdr.c
│   ├── bibliotheque_clnt.c
│   ├── bibliotheque_svc.c
│   ├── bibliotheque_server.c
│   └── bibliotheque_client.c
└── rmi/
    ├── bin/
    └── src/
        ├── library/
        │   ├── Livre.java
        │   ├── Bibliotheque.java
        │   └── GestionBibliotheque.java
        └── rmi/
            ├── ServiceBibliotheque.java
            ├── ThemeInvalideException.java
            ├── ServiceBibliothequeImpl.java
            ├── ServeurBibliothequeRMI.java
            └── ClientBibliothequeRMI.java
```

## 1. Prérequis

- **Système** : Linux (Debian/Ubuntu) ou WSL pour la partie ONC RPC ; Linux, WSL, Windows ou macOS pour la partie Java RMI.
- **Chaîne de compilation et middleware ONC RPC (C / TI-RPC)** :
  - `gcc` et `make`
  - `rpcgen`
  - `libtirpc-dev`
  - `rpcbind` (et l'utilitaire `rpcinfo`)
- **Environnement Java** : JDK installé (`javac` et `java` accessibles dans le `PATH`).

Installation des paquets nécessaires sous Debian/Ubuntu ou WSL :

```bash
sudo apt update
sudo apt install -y build-essential rpcbind libtirpc-dev rpcsvc-proto
```

Vérification rapide des outils installés :

```bash
gcc --version
rpcgen --version
javac -version
java -version
```

## 2. Partie ONC RPC : génération, compilation et lancement

Toutes les commandes ci-dessous s'exécutent depuis le répertoire `tp3/rpc/`.

```bash
cd tp3/rpc
```

### 2.1. Génération des talons avec `rpcgen`

Lors de l'initialisation à partir de `bibliotheque.x`, générer les talons, les filtres XDR, les modèles et le Makefile :

```bash
rpcgen -a bibliotheque.x
```

Fichiers produits :

- `bibliotheque.h`, `bibliotheque_xdr.c`, `bibliotheque_clnt.c`, `bibliotheque_svc.c` : fichiers générés à ne pas modifier manuellement.
- `bibliotheque_server.c`, `bibliotheque_client.c` : modèles à compléter avec la logique du serveur et du client.
- `Makefile.bibliotheque` : à adapter pour TI-RPC en ajoutant `-I/usr/include/tirpc` dans `CFLAGS` et en remplaçant `-lnsl` par `-ltirpc` dans `LDLIBS` (déjà configuré dans le fichier du projet).

> **Attention** : si `bibliotheque_server.c` et `bibliotheque_client.c` sont déjà complétés, ne pas exécuter `make -f Makefile.bibliotheque clean`, car la cible `clean` générée par `rpcgen` supprime aussi ces deux fichiers sources. Pour nettoyer uniquement les fichiers objets et les exécutables :
>
> ```bash
> rm -f *.o bibliotheque_client bibliotheque_server
> ```

### 2.2. Compilation

Compiler le serveur et le client à l'aide du Makefile adapté à TI-RPC :

```bash
make -f Makefile.bibliotheque
```

Cette commande génère les deux exécutables `bibliotheque_server` et `bibliotheque_client`.

### 2.3. Vérification et démarrage de `rpcbind`

Le service `rpcbind` doit être actif avant le lancement du serveur RPC.

Sous Linux avec `systemd` :

```bash
sudo systemctl status rpcbind
sudo systemctl start rpcbind
```

Sous WSL (ou système sans `systemd`) :

```bash
sudo service rpcbind status
sudo service rpcbind start
```

### 2.4. Lancement du serveur et observation avec `rpcinfo`

Dans un premier terminal (dans `tp3/rpc/`), démarrer le serveur :

```bash
./bibliotheque_server
```

Dans un second terminal, vérifier l'enregistrement auprès de `rpcbind` (le numéro de programme hexadécimal `0x20262027` correspond à `539369511` en décimal, version `1`) :

```bash
rpcinfo -p localhost
rpcinfo -t localhost 539369511 1
```

Relever dans la sortie de `rpcinfo -p localhost` les ports dynamiques attribués au programme `539369511` pour `udp` et pour `tcp`.

### 2.5. Lancement du client RPC

Syntaxe générale :

```bash
./bibliotheque_client <hote> <tcp|udp> LISTE
./bibliotheque_client <hote> <tcp|udp> RECHERCHE [theme]
```

Exemples d'exécution en local (`127.0.0.1`) :

```bash
./bibliotheque_client 127.0.0.1 tcp LISTE
./bibliotheque_client 127.0.0.1 udp LISTE
./bibliotheque_client 127.0.0.1 tcp RECHERCHE JAVA
./bibliotheque_client 127.0.0.1 tcp RECHERCHE " java "
./bibliotheque_client 127.0.0.1 tcp RECHERCHE HISTOIRE
./bibliotheque_client 127.0.0.1 tcp RECHERCHE ""
```

Le client affiche localement le résultat au format `OK;<nombre>;<id1>:<titre1>;<id2>:<titre2>` ou `ERR;REQUETE_INVALIDE` (ce format texte est uniquement un affichage local et n'est jamais envoyé sur le réseau). En cas d'erreur réseau ou de serveur arrêté, l'échec est signalé par `clnt_pcreateerror` ou `clnt_perror`.

## 3. Partie Java RMI : compilation et lancement

Toutes les commandes ci-dessous s'exécutent depuis le répertoire `tp3/rmi/`.

```bash
cd tp3/rmi
```

### 3.1. Compilation

Créer le répertoire de sortie `bin/` puis compiler les packages `library` et `rmi` :

```bash
mkdir -p bin
javac -d bin src/library/*.java src/rmi/*.java
```

### 3.2. Lancement du serveur RMI

Dans un premier terminal (dans `tp3/rmi/`) :

```bash
java -cp bin rmi.ServeurBibliothequeRMI
```

Le serveur crée le registre RMI sur le port `1099`, exporte l'objet distant `ServiceBibliothequeImpl` sur le port fixe `5002` et l'enregistre sous le nom `ServiceBibliotheque`. Le processus reste actif tant que l'objet est exporté.

### 3.3. Lancement du client RMI

Syntaxe générale (`hote` vaut `127.0.0.1` et `port` vaut `1099` par défaut) :

```bash
java -cp bin rmi.ClientBibliothequeRMI [hote] [port]
```

Dans un second terminal (dans `tp3/rmi/`), lancer le client en local :

```bash
java -cp bin rmi.ClientBibliothequeRMI
```

À l'invite `Request (LISTE or RECHERCHE;theme):`, saisir l'une des commandes suivantes :

- `LISTE`
- `RECHERCHE;JAVA`
- `RECHERCHE; java`
- `RECHERCHE;HISTOIRE`
- `RECHERCHE;` (ou `RECHERCHE;`)

Le client affiche la classe du talon distant (`Stub class`), la classe de la liste reçue (`List class`), puis le résultat au format local (`OK;<nombre>;<id1>:<titre1>;<id2>:<titre2>` ou `ERR;REQUETE_INVALIDE`). Les erreurs `ThemeInvalideException`, `NotBoundException` et `RemoteException` sont traitées séparément.

## 4. Déploiement sur deux machines (postes distincts)

Placer les serveurs (`bibliotheque_server` et `ServeurBibliothequeRMI`) sur le poste serveur, et les clients (`bibliotheque_client` et `ClientBibliothequeRMI`) sur le poste client.

Pour la partie RMI, le poste client doit disposer au minimum du contrat partagé (`library.Livre`, `rmi.ServiceBibliotheque`, `rmi.ThemeInvalideException`) ainsi que de `rmi.ClientBibliothequeRMI`.

### 4.1. Adresse réelle du serveur

Sur le poste client, remplacer `127.0.0.1` (ou `localhost`) par l'adresse IP réelle du poste serveur, notée `<adresse_serveur>` ci-dessous (observable sur le poste serveur via `hostname -I` ou `ip a`).

### 4.2. Ports à ouvrir sur le poste serveur

Faire valider les règles pare-feu par l'enseignant sans désactiver globalement les protections des postes.

| Middleware   | Étape 1 (localisation)                     | Étape 2 (appel du service)                                                                                                                   |
| :----------- | :----------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------- |
| **ONC RPC**  | Port **`111` (TCP et UDP)** pour `rpcbind` | **Ports dynamiques (TCP et UDP)** attribués au programme `539369511`, relevés sur le serveur avec `rpcinfo -p localhost` après son démarrage |
| **Java RMI** | Port **`1099` (TCP)** pour le registre RMI | Port **`5002` (TCP)** pour l'objet distant exporté (`super(5002)`)                                                                           |

> **Remarque RPC** : les ports attribués au serveur RPC par le système ne sont pas fixés à l'avance et changent à chaque redémarrage du serveur. Il faut donc les relever avec `rpcinfo -p localhost` après lancement avant d'ouvrir les règles correspondantes.

### 4.3. Lancement du serveur RMI avec `-Djava.rmi.server.hostname`

Sur le poste serveur, lancer le serveur RMI avec l'option système suivante :

```bash
java -cp bin -Djava.rmi.server.hostname=<adresse_serveur> rmi.ServeurBibliothequeRMI
```

**Pourquoi cette option est nécessaire :** le talon (_stub_) RMI transmis au client par le registre contient directement l'adresse de l'hôte du serveur que le client doit contacter pour exécuter les appels distants (sur le port `5002`). Si le serveur inscrit par défaut une adresse de boucle locale (`127.0.0.1` ou `127.0.1.1`), la consultation du registre sur `<adresse_serveur>:1099` réussit, mais l'appel de méthode échoue ensuite car le client tente de joindre le port `5002` sur sa propre machine. L'option `-Djava.rmi.server.hostname=<adresse_serveur>` impose l'adresse réseau réelle du serveur dans le talon.

### 4.4. Exécution depuis le poste client

**ONC RPC :**

```bash
rpcinfo -p <adresse_serveur>
./bibliotheque_client <adresse_serveur> tcp LISTE
./bibliotheque_client <adresse_serveur> udp LISTE
./bibliotheque_client <adresse_serveur> tcp RECHERCHE JAVA
./bibliotheque_client <adresse_serveur> tcp RECHERCHE ""
```

**Java RMI :**

```bash
java -cp bin rmi.ClientBibliothequeRMI <adresse_serveur> 1099
```
