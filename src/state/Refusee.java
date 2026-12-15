package state;

import model.ActionRefuseeException;
import model.Demande;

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
