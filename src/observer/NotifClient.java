package observer;

import factorymethod.Demande;
import model.Client;

/**
 * Prévient le client de la décision du propriétaire et de la conclusion d'une vente.
 * Le message est déposé dans sa boîte de réception : la console et l'interface
 * l'affichent elles-mêmes (aucun affichage dans le métier, DIP).
 */
public class NotifClient implements ObservateurDemande {

    private final Client client;

    public NotifClient(Client client) {
        this.client = client;
    }

    @Override
    public void reagir(EvenementDemande evt) {
        Demande demande = evt.demande();
        String votre = "Votre " + demande.getLibelle() + " n°" + demande.getId();
        String message = switch (evt.type()) {
            case DEMANDE_ACCEPTEE -> votre + " a été acceptée";
            case DEMANDE_REFUSEE -> votre + " a été refusée";
            case VENTE_CONCLUE -> "Achat conclu : « " + demande.getAnnonce().getBien() + " » (contrat n°"
                    + demande.getContrat().getId() + ")";
            default -> null;   // nouvelle demande : c'est le client lui-même qui l'a envoyée
        };
        if (message != null) {
            client.recevoirNotification(message);
        }
    }
}
