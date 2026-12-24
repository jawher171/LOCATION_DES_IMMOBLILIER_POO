package state;

import model.ActionRefuseeException;
import templatemethod.ContratVente;

/** État final. */
public class Annulee implements EtatContratVente {

    @Override
    public void conclure(ContratVente c) {
        throw new ActionRefuseeException("le contrat de vente n°" + c.getId() + " est ANNULEE (état final).");
    }

    @Override
    public void annuler(ContratVente c) {
        throw new ActionRefuseeException("le contrat de vente n°" + c.getId() + " est déjà annulé.");
    }

    @Override
    public boolean autoriserPaiement() {
        return false;
    }

    @Override
    public String getNom() {
        return "ANNULEE";
    }
}
