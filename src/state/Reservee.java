package state;

import model.ActionRefuseeException;
import model.Annonce;

public class Reservee implements EtatAnnonce {

    @Override
    public void recevoirDemande(Annonce a) {
        throw new ActionRefuseeException("l'annonce n°" + a.getId() + " est RESERVEE : elle n'accepte plus de demandes.");
    }

    @Override
    public void reserver(Annonce a) {
        throw new ActionRefuseeException("l'annonce n°" + a.getId() + " est déjà réservée.");
    }

    /** Contrat annulé avant son terme : l'annonce redevient publiée. */
    @Override
    public void liberer(Annonce a) {
        a.setEtat(new Publiee());
    }

    /** Location activée ou vente conclue. */
    @Override
    public void cloturer(Annonce a) {
        a.setEtat(new Cloturee());
    }

    @Override
    public void retirer(Annonce a) {
        throw new ActionRefuseeException("l'annonce n°" + a.getId() + " est réservée et ne peut pas être retirée.");
    }

    @Override
    public String getNom() {
        return "RESERVEE";
    }

    @Override
    public boolean estActive() {
        return true;
    }
}
