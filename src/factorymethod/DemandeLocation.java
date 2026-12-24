package factorymethod;

import decorator.OptionTarif;
import decorator.Tarif;
import decorator.TarifBase;
import java.util.Map;
import model.AnnonceLocation;
import model.Client;
import strategy.PaymentStrategy;
import templatemethod.ContratLocation;

/**
 * Factory Method : creerContrat() crée un ContratLocation.
 * State et Observer sont hérités de Demande ; Decorator : les options enveloppent le loyer.
 */
public class DemandeLocation extends Demande {

    public DemandeLocation(Client client, AnnonceLocation annonce) {
        super(client, annonce);
    }

    /**
     * Factory Method : crée un ContratLocation à l'état EnPreparation.
     * Decorator : le loyer de base est enveloppé par chaque option choisie.
     * Les dates sont saisies ensuite (definirDates), comme à l'étape 4 de la fiche (5.1).
     */
    @Override
    public ContratLocation creerContrat(PaymentStrategy mode, Map<String, Double> options) {
        verifierCreationContrat(mode);
        Tarif tarif = new TarifBase(getAnnonce().getPrix(), "Loyer");
        if (options != null) {
            for (Map.Entry<String, Double> option : options.entrySet()) {
                tarif = OptionTarif.ajouterOption(tarif, option.getKey(), option.getValue());
            }
        }
        ContratLocation contrat = new ContratLocation(this, mode, tarif);
        enregistrerContrat(contrat);
        return contrat;
    }

    @Override
    public String getLibelle() {
        return "demande";
    }

    @Override
    public String getDesignation() {
        return "la demande n°" + getId();
    }
}
