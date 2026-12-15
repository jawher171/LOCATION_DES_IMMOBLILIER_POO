package model;

import java.util.Map;
import strategy.PaymentStrategy;
import tarif.TarifBase;

public class OffreAchat extends Demande {

    public OffreAchat(Client client, AnnonceVente annonce) {
        super(client, annonce);
    }

    /** Factory Method : crée un ContratVente. Pas d'options pour une vente (RG-12). */
    @Override
    public ContratVente creerContrat(PaymentStrategy mode, Map<String, Double> options) {
        verifierCreationContrat(mode);
        if (options != null && !options.isEmpty()) {
            throw new ActionRefuseeException("les options (charges, parking, assurance) ne concernent que la location.");
        }
        ContratVente contrat = new ContratVente(this, mode, new TarifBase(getAnnonce().getPrix(), "Prix de vente"));
        enregistrerContrat(contrat);
        return contrat;
    }

    @Override
    public String getLibelle() {
        return "offre";
    }

    @Override
    public String getDesignation() {
        return "l'offre n°" + getId();
    }
}
