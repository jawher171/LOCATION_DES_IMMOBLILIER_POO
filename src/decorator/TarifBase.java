package decorator;

import model.ActionRefuseeException;
import model.Format;

/** Composant concret : le loyer mensuel ou le prix de vente, sans option. */
public class TarifBase implements Tarif {

    private final double montant;
    private final String description;

    public TarifBase(double montant, String description) {
        if (montant <= 0) {
            throw new ActionRefuseeException("le montant de base doit être strictement positif.");
        }
        this.montant = montant;
        this.description = description;
    }

    @Override
    public double getMontant() {
        return montant;
    }

    @Override
    public String getDescription() {
        return description + " " + Format.montant(montant) + " DT";
    }
}
