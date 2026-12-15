package observer;

import model.Client;
import model.Demande;
import model.TypeEvenement;

/** Prévient le client de la décision du propriétaire et de la conclusion d'une vente. */
public class NotifClient implements DemandeListener {

    private final Client client;

    public NotifClient(Client client) {
        this.client = client;
    }

    @Override
    public void actualiser(Demande demande, TypeEvenement evenement) {
        String votre = "Votre " + demande.getLibelle() + " n°" + demande.getId();
        String message = switch (evenement) {
            case DEMANDE_ACCEPTEE -> votre + " a été acceptée";
            case DEMANDE_REFUSEE -> votre + " a été refusée";
            case VENTE_CONCLUE -> "Achat conclu : « " + demande.getAnnonce().getBien() + " » (contrat n°"
                    + demande.getContrat().getId() + ")";
            default -> null;   // nouvelle demande : c'est le client lui-même qui l'a envoyée
        };
        if (message != null) {
            client.recevoirNotification(message);
            System.out.println("  [Notif -> " + client.getPrenom() + "] " + message);
        }
    }
}
