package state;

import templatemethod.ContratLocation;

/** Pattern State (contrat de location). */
public interface EtatContratLocation {

    void activer(ContratLocation c);

    void expirer(ContratLocation c);

    void resilier(ContratLocation c);

    /** Utilisée par l'étape verifierAutorisation() du Template Method : vraie seulement pour Actif. */
    boolean autoriserPaiement();

    /** EN_PREPARATION, ACTIF, EXPIRE, RESILIE. */
    String getNom();
}
