package state;

import factorymethod.Demande;
import model.ActionRefuseeException;

/** État final. */
public class Refusee implements EtatDemande {

    @Override
    public void accepter(Demande d) {
        throw new ActionRefuseeException(d.getDesignation() + " est déjà REFUSEE.");
    }

    @Override
    public void refuser(Demande d) {
        throw new ActionRefuseeException(d.getDesignation() + " est déjà REFUSEE.");
    }

    @Override
    public String getNom() {
        return "REFUSEE";
    }
}
