package state;

import model.Demande;
import model.TypeEvenement;

public class EnAttente implements EtatDemande {

    @Override
    public void accepter(Demande d) {
        d.getAnnonce().reserver();                            // d'abord l'annonce : elle peut refuser (déjà réservée...)
        d.setEtat(new Acceptee());
        d.notifierListeners(TypeEvenement.DEMANDE_ACCEPTEE);  // Observer : le client est prévenu
    }

    @Override
    public void refuser(Demande d) {
        d.setEtat(new Refusee());                             // l'annonce reste Publiee
        d.notifierListeners(TypeEvenement.DEMANDE_REFUSEE);
    }

    @Override
    public String getNom() {
        return "EN_ATTENTE";
    }
}
