const MAX_ID = 8;
const MAX_TITRE = 64;
const MAX_THEME = 32;
const MAX_LIVRES = 16;

typedef string theme_t<MAX_THEME>;

struct livre_rpc {
  string id<MAX_ID>;
  string titre<MAX_TITRE>;
};

typedef livre_rpc liste_livres<MAX_LIVRES>;

enum statut_t {
  STATUT_OK = 0,
  STATUT_REQUETE_INVALIDE = 1
};

union resultat_livres switch (statut_t statut) {
  case STATUT_OK: liste_livres livres;
  default: void;
};

program BIBLIOTHEQUE_PROG {
  version BIBLIOTHEQUE_VERS {
    resultat_livres LISTER_LIVRES(void) = 1;
    resultat_livres RECHERCHER_PAR_THEME(theme_t) = 2;
  } = 1;
} = 0x20262027;
