package strategy;

import java.util.UUID;
import model.Paiement;
import templatemethod.Contrat;

/** Cryptomonnaie : la transaction est simulée puis confirmée. */
public class CryptoPayment implements PaymentStrategy {

    private final String cryptomonnaie;

    public CryptoPayment(String cryptomonnaie) {
        this.cryptomonnaie = cryptomonnaie;
    }

    @Override
    public Paiement payer(Contrat contrat, double montant) {
        String transaction = "0x" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return new Paiement(contrat, montant, transaction, "Transaction " + cryptomonnaie + " simulée");
    }

    /** Simulation : la transaction est toujours confirmée par le réseau. */
    @Override
    public boolean valider(Paiement paiement) {
        return true;
    }

    @Override
    public String getNomMode() {
        return "Cryptomonnaie";
    }

    public String getCryptomonnaie() {
        return cryptomonnaie;
    }
}
