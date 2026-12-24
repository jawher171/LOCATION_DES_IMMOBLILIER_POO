package decorator;

import model.ActionRefuseeException;
import model.Format;

/**
 * Décorateur abstrait : il EST un Tarif et il CONTIENT un Tarif.
 * Par défaut il renvoie le montant et la description du tarif enveloppé ;
 * chaque option concrète y ajoute sa part. On peut donc empiler les options
 * dans n'importe quel ordre, sans créer de sous-classe « LoyerAvecChargesEtParking ».
 */
public abstract class OptionTarif implements Tarif {

    private final Tarif tarif;

    protected OptionTarif(Tarif tarif) {
        if (tarif == null) {
            throw new ActionRefuseeException("une option enveloppe toujours un tarif.");
        }
        this.tarif = tarif;
    }

    @Override
    public double getMontant() {
        return tarif.getMontant();
    }

    @Override
    public String getDescription() {
        return tarif.getDescription();
    }

    protected static double verifierMontant(double montant) {
        if (montant <= 0) {
            throw new ActionRefuseeException("le montant d'une option doit être strictement positif.");
        }
        return montant;
    }

    /** Enveloppe « tarif » avec l'option nommée (charges, parking ou assurance). */
    public static Tarif ajouterOption(Tarif tarif, String nom, double montant) {
        return switch (Format.normaliser(nom)) {
            case "charges" -> new Charges(tarif, montant);
            case "parking" -> new Parking(tarif, montant);
            case "assurance" -> new Assurance(tarif, montant);
            default -> throw new ActionRefuseeException("option inconnue : « " + nom + " » (charges, parking ou assurance).");
        };
    }
}
