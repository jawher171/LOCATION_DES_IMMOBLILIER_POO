package state;

import factorymethod.Demande;

public class EnAttente implements EtatDemande {

    @Override
    public void accepter(Demande d) {
        d.getAnnonce().reserver();                            // d'abord l'annonce : elle peut refuser (déjà réservée...)
        d.setEtat(new Acceptee());                            // la Demande publie ensuite l'événement
    }

    @Override
    public void refuser(Demande d) {
        d.setEtat(new Refusee());                             // l'annonce reste Publiee
    }

    @Override
    public String getNom() {
        return "EN_ATTENTE";
    }
}
