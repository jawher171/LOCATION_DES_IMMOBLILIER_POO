package state;

import java.time.LocalDate;
import model.ActionRefuseeException;
import templatemethod.ContratLocation;

public class Actif implements EtatContratLocation {

    @Override
    public void activer(ContratLocation c) {
        throw new ActionRefuseeException("le contrat n°" + c.getId() + " est déjà actif.");
    }

    /** Garde : la date de fin est atteinte. */
    @Override
    public void expirer(ContratLocation c) {
        if (LocalDate.now().isBefore(c.getDateFin())) {
            throw new ActionRefuseeException("la date de fin du contrat n°" + c.getId() + " (" + c.getDateFin()
                    + ") n'est pas encore atteinte.");
        }
        c.setEtat(new Expire());
    }

    /** L'annonce reste Cloturee : le bien a bien été loué. */
    @Override
    public void resilier(ContratLocation c) {
        c.setEtat(new Resilie());
    }

    @Override
    public boolean autoriserPaiement() {
        return true;
    }

    @Override
    public String getNom() {
        return "ACTIF";
    }
}
