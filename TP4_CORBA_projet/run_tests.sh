#!/bin/bash
# Lance orbd + serveur, execute tous les essais guides du TP4, puis arrete tout.
# Pre-requis : JDK 8 (idlj, orbd). Usage : ./run_tests.sh
unset JAVA_TOOL_OPTIONS
export PATH=/usr/lib/jvm/java-8-openjdk-amd64/bin:$PATH
cd "$(dirname "$0")"; mkdir -p run logs; cd run; rm -f service.ior ../logs/*.log
CP=../classes
FILTRE='^Picked|^\s+at |WARNING|^Dec |^$|vmcid|Caused by|\.\.\. [0-9]+ more|^org\.omg|^Exception|^\s*\.\.\.'
C() { java -cp $CP ClientBibliothequeCORBA -ORBInitialHost localhost -ORBInitialPort 1050 "$@" 2>&1 | grep -Ev "$FILTRE"; }
CI() { java -cp $CP ClientBibliothequeCORBA --ior service.ior "$@" 2>&1 | grep -Ev "$FILTRE"; }

orbd -ORBInitialPort 1050 -ORBInitialHost localhost > ../logs/orbd.log 2>&1 &  ORBD=$!
sleep 3
java -cp $CP ServeurBibliothequeCORBA -ORBInitialPort 1050 -ORBInitialHost localhost > ../logs/serveur.log 2>&1 & SRV=$!
sleep 4
{
echo "### E1  LISTE par le nommage";             C LISTE
echo "### E2  LISTE par l'IOR";                  CI LISTE
echo "### E3  RECHERCHE JAVA";                   C RECHERCHE JAVA
echo "### E4  RECHERCHE ' java '";               C RECHERCHE " java "
echo "### E5  RECHERCHE HISTOIRE";               C RECHERCHE HISTOIRE
echo "### E6  RECHERCHE theme vide";             C RECHERCHE ""
echo "### E7  requete valide apres theme vide";  C RECHERCHE Reseaux
echo "### E8  RECHERCHE null";                   C RECHERCHE_NULL
echo "### E9  nom inexistant";                   C --nom Inexistant LISTE
echo "### E10 deux clients successifs";          C LISTE; C RECHERCHE Systemes
kill $SRV; wait $SRV 2>/dev/null; sleep 1
echo "### E11 serveur arrete, orbd actif : resolution du nom puis appel"
C LISTE
echo "### E12 serveur arrete : client par IOR";  CI LISTE
} > ../logs/essais.log 2>&1
kill $ORBD 2>/dev/null; wait $ORBD 2>/dev/null
echo "appels serveur avec theme null : $(grep -c 'theme=null' ../logs/serveur.log)" >> ../logs/essais.log
echo "IOR (extrait) : $(cut -c1-60 service.ior)..." >> ../logs/essais.log
