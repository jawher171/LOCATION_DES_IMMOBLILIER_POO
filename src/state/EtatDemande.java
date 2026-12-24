package state;

import factorymethod.Demande;

/** Pattern State (demande de location ou offre d'achat). */
public interface EtatDemande {

    void accepter(Demande d);

    void refuser(Demande d);

    /** EN_ATTENTE, ACCEPTEE, REFUSEE. */
    String getNom();

    /** Seule une demande acceptée peut donner lieu à un contrat (RG-07). */
    default boolean permetContrat() {
        return false;
    }
}
