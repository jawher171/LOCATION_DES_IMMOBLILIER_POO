package state;

import model.ActionRefuseeException;
import templatemethod.ContratVente;

/** État final. */
public class Conclue implements EtatContratVente {

    @Override
    public void conclure(ContratVente c) {
        throw new ActionRefuseeException("le contrat de vente n°" + c.getId() + " est déjà conclu.");
    }

    @Override
    public void annuler(ContratVente c) {
        throw new ActionRefuseeException("le contrat de vente n°" + c.getId() + " est déjà conclu : il ne peut plus être annulé.");
    }

    @Override
    public boolean autoriserPaiement() {
        return false;
    }

    @Override
    public String getNom() {
        return "CONCLUE";
    }
}
