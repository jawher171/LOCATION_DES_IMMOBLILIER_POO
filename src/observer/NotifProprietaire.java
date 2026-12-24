package observer;

import factorymethod.Demande;
import model.Proprietaire;

/**
 * Prévient le propriétaire d'une nouvelle demande et d'une vente conclue.
 * Le message est déposé dans sa boîte de réception (aucun affichage dans le métier, DIP).
 */
public class NotifProprietaire implements ObservateurDemande {

    private final Proprietaire proprietaire;

    public NotifProprietaire(Proprietaire proprietaire) {
        this.proprietaire = proprietaire;
    }

    @Override
    public void reagir(EvenementDemande evt) {
        Demande demande = evt.demande();
        String bien = "« " + demande.getAnnonce().getBien() + " »";
        String message = switch (evt.type()) {
            case NOUVELLE_DEMANDE -> "Nouvelle " + demande.getLibelle() + " pour " + bien + " (n°" + demande.getId() + ")";
            case VENTE_CONCLUE -> "Vente conclue pour " + bien + " (contrat n°" + demande.getContrat().getId() + ")";
            default -> null;   // acceptation ou refus : c'est le propriétaire lui-même qui a agi
        };
        if (message != null) {
            proprietaire.recevoirNotification(message);
        }
    }
}
