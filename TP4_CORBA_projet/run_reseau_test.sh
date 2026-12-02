#!/bin/bash
# Verifie le contenu de l'IOR (hote/port) avec et sans -Dcom.sun.CORBA.ORBServerHost
unset JAVA_TOOL_OPTIONS
export PATH=/usr/lib/jvm/java-8-openjdk-amd64/bin:$PATH
cd "$(dirname "$0")"; mkdir -p run; cd run; CP=../classes
IP=${1:-$(hostname -I | awk '{print $1}')}
decode() { python3 - "$1" <<'PY'
import sys,struct
b=bytes.fromhex(open(sys.argv[1]).read().strip()[4:])
i=b.find(b'IDL:'); j=b.find(b'\x00',i); print("  type id :",b[i:j].decode())
# profil IIOP : cherche l'adresse IPv4 en texte
import re
m=re.search(rb'(\d{1,3}(?:\.\d{1,3}){3})\x00',b)
host=m.group(1).decode(); k=m.end()
k=(k+1)&~1
port=struct.unpack('>H',b[k:k+2])[0] if True else 0
print("  hote    :",host); print("  port    :",port)
PY
}
orbd -ORBInitialPort 1050 -ORBInitialHost localhost >/dev/null 2>&1 & O=$!; sleep 3
echo "== Serveur lance SANS ORBServerHost"
java -cp $CP ServeurBibliothequeCORBA -ORBInitialPort 1050 -ORBInitialHost localhost >/dev/null 2>&1 & S=$!; sleep 4
decode service.ior; kill $S; wait $S 2>/dev/null
echo "== Serveur lance AVEC -Dcom.sun.CORBA.ORBServerHost=$IP"
java -Dcom.sun.CORBA.ORBServerHost=$IP -cp $CP ServeurBibliothequeCORBA -ORBInitialPort 1050 -ORBInitialHost localhost >/dev/null 2>&1 & S=$!; sleep 4
decode service.ior
echo "-- client par IOR avec cette IOR :"; java -cp $CP ClientBibliothequeCORBA --ior service.ior LISTE 2>&1 | grep -E "^OK|^ERREUR"
kill $S $O 2>/dev/null; wait 2>/dev/null
