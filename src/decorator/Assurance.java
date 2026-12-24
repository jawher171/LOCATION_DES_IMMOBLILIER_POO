package decorator;

import model.Format;

/** Décorateur concret : ajoute son montant (assurance) au tarif qu'il enveloppe. */
public class Assurance extends OptionTarif {

    private final double montant;

    public Assurance(Tarif tarif, double montant) {
        super(tarif);
        this.montant = verifierMontant(montant);
    }

    @Override
    public double getMontant() {
        return super.getMontant() + montant;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + assurance " + Format.montant(montant) + " DT";
    }
}
