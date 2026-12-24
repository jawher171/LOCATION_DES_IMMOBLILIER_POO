package decorator;

import model.Format;

/** Décorateur concret : ajoute son montant (charges) au tarif qu'il enveloppe. */
public class Charges extends OptionTarif {

    private final double montant;

    public Charges(Tarif tarif, double montant) {
        super(tarif);
        this.montant = verifierMontant(montant);
    }

    @Override
    public double getMontant() {
        return super.getMontant() + montant;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + charges " + Format.montant(montant) + " DT";
    }
}
