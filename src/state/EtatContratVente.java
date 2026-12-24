package state;

import templatemethod.ContratVente;

/** Pattern State (contrat de vente). */
public interface EtatContratVente {

    void conclure(ContratVente c);

    void annuler(ContratVente c);

    /** Vraie seulement pour EnAttentePaiement. */
    boolean autoriserPaiement();

    /** EN_ATTENTE_PAIEMENT, CONCLUE, ANNULEE. */
    String getNom();
}
