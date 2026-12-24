package state;

import model.ActionRefuseeException;
import templatemethod.ContratLocation;

/** État final. */
public class Resilie implements EtatContratLocation {

    private ActionRefuseeException refus(ContratLocation c) {
        return new ActionRefuseeException("le contrat n°" + c.getId() + " est RESILIE (état final).");
    }

    @Override
    public void activer(ContratLocation c) {
        throw refus(c);
    }

    @Override
    public void expirer(ContratLocation c) {
        throw refus(c);
    }

    @Override
    public void resilier(ContratLocation c) {
        throw refus(c);
    }

    @Override
    public boolean autoriserPaiement() {
        return false;
    }

    @Override
    public String getNom() {
        return "RESILIE";
    }
}
