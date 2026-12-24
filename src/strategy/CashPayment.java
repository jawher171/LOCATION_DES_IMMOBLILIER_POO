package strategy;

import model.Paiement;
import templatemethod.Contrat;

/** Espèces : le paiement reste EN_ATTENTE jusqu'à la confirmation du propriétaire. */
public class CashPayment implements PaymentStrategy {

    private static int compteurRecus = 0;

    @Override
    public Paiement payer(Contrat contrat, double montant) {
        String reference = String.format("ESP-%06d", ++compteurRecus);
        return new Paiement(contrat, montant, reference, "Remise en main propre, à confirmer par le propriétaire");
    }

    /** Jamais validé automatiquement : c'est le propriétaire qui confirme (Proprietaire.confirmerEspeces). */
    @Override
    public boolean valider(Paiement paiement) {
        return false;
    }

    @Override
    public String getNomMode() {
        return "Espèces";
    }
}
