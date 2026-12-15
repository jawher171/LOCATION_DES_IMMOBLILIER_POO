package state;

import model.ActionRefuseeException;
import model.Annonce;

public class Publiee implements EtatAnnonce {

    @Override
    public void recevoirDemande(Annonce a) {
        // Autorisé : une annonce publiée reçoit des demandes et ne change pas d'état.
    }

    @Override
    public void reserver(Annonce a) {
        a.setEtat(new Reservee());
    }

    @Override
    public void liberer(Annonce a) {
        throw new ActionRefuseeException("l'annonce n°" + a.getId() + " n'est pas réservée.");
    }

    @Override
    public void cloturer(Annonce a) {
        throw new ActionRefuseeException("l'annonce n°" + a.getId() + " doit être réservée avant d'être clôturée.");
    }

    @Override
    public void retirer(Annonce a) {
        a.setEtat(new Retiree());
    }

    @Override
    public String getNom() {
        return "PUBLIEE";
    }

    @Override
    public boolean estPubliee() {
        return true;
    }

    @Override
    public boolean estActive() {
        return true;
    }
}
