package state;

import factorymethod.Demande;
import model.ActionRefuseeException;

/** État final. */
public class Acceptee implements EtatDemande {

    @Override
    public void accepter(Demande d) {
        throw new ActionRefuseeException(d.getDesignation() + " est déjà ACCEPTEE.");
    }

    @Override
    public void refuser(Demande d) {
        throw new ActionRefuseeException(d.getDesignation() + " est déjà ACCEPTEE.");
    }

    @Override
    public String getNom() {
        return "ACCEPTEE";
    }

    @Override
    public boolean permetContrat() {
        return true;
    }
}
