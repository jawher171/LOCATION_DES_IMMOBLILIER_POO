package strategy;

import model.Paiement;
import templatemethod.Contrat;

/** Virement simulé : validé par sa référence bancaire. */
public class BankPayment implements PaymentStrategy {

    private static int compteurVirements = 0;

    @Override
    public Paiement payer(Contrat contrat, double montant) {
        String reference = String.format("VIR-%06d", ++compteurVirements);
        return new Paiement(contrat, montant, reference, "Virement bancaire simulé");
    }

    /** Simulation : la banque accepte une référence au bon format, sinon le paiement échoue. */
    @Override
    public boolean valider(Paiement paiement) {
        boolean valide = paiement.getReference() != null && paiement.getReference().matches("VIR-\\d{6}");
        if (!valide) {
            paiement.echouer();
        }
        return valide;
    }

    @Override
    public String getNomMode() {
        return "Bancaire";
    }
}
