package observer;

import model.Demande;
import model.Proprietaire;
import model.TypeEvenement;

/** Prévient le propriétaire d'une nouvelle demande et d'une vente conclue. */
public class NotifProprietaire implements DemandeListener {

    private final Proprietaire proprietaire;

    public NotifProprietaire(Proprietaire proprietaire) {
        this.proprietaire = proprietaire;
    }

    @Override
    public void actualiser(Demande demande, TypeEvenement evenement) {
        String bien = "« " + demande.getAnnonce().getBien() + " »";
        String message = switch (evenement) {
            case NOUVELLE_DEMANDE -> "Nouvelle " + demande.getLibelle() + " pour " + bien + " (n°" + demande.getId() + ")";
            case VENTE_CONCLUE -> "Vente conclue pour " + bien + " (contrat n°" + demande.getContrat().getId() + ")";
            default -> null;   // acceptation ou refus : c'est le propriétaire lui-même qui a agi
        };
        if (message != null) {
            proprietaire.recevoirNotification(message);
            System.out.println("  [Notif -> " + proprietaire.getPrenom() + "] " + message);
        }
    }
}
