package strategy;

import model.ActionRefuseeException;
import model.Format;
import model.Paiement;
import templatemethod.Contrat;

/**
 * Pattern Strategy : chaque mode de paiement a sa propre logique derrière cette interface.
 * Le contrat garde une seule stratégie, choisie à sa création (RG-08).
 * Ajouter un mode (chèque...) = une nouvelle classe, sans toucher aux contrats.
 */
public interface PaymentStrategy {

    /** Crée le paiement (simulé) avec les informations propres au mode. */
    Paiement payer(Contrat contrat, double montant);

    /** Vrai si le paiement peut être confirmé tout de suite. */
    boolean valider(Paiement paiement);

    String getNomMode();

    /** Traduit un nom saisi par l'utilisateur en stratégie. */
    static PaymentStrategy depuisNom(String nom) {
        return switch (Format.normaliser(nom)) {
            case "bancaire", "banque", "virement" -> new BankPayment();
            case "especes", "espece", "cash" -> new CashPayment();
            case "cryptomonnaie", "crypto" -> new CryptoPayment("USDT");
            default -> throw new ActionRefuseeException("mode de paiement inconnu : « " + nom
                    + " » (bancaire, especes ou cryptomonnaie).");
        };
    }
}
