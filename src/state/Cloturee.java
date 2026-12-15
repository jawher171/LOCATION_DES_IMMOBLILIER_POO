package state;

import model.ActionRefuseeException;
import model.Annonce;

/** État final : toute action est refusée. */
public class Cloturee implements EtatAnnonce {

    private ActionRefuseeException refus(Annonce a) {
        return new ActionRefuseeException("l'annonce n°" + a.getId() + " est CLOTUREE (état final).");
    }

    @Override
    public void recevoirDemande(Annonce a) {
        throw refus(a);
    }

    @Override
    public void reserver(Annonce a) {
        throw refus(a);
    }

    @Override
    public void liberer(Annonce a) {
        throw refus(a);
    }

    @Override
    public void cloturer(Annonce a) {
        throw refus(a);
    }

    @Override
    public void retirer(Annonce a) {
        throw refus(a);
    }

    @Override
    public String getNom() {
        return "CLOTUREE";
    }
}
