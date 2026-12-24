package decorator;

import model.Format;

/** Décorateur concret : ajoute son montant (parking) au tarif qu'il enveloppe. */
public class Parking extends OptionTarif {

    private final double montant;

    public Parking(Tarif tarif, double montant) {
        super(tarif);
        this.montant = verifierMontant(montant);
    }

    @Override
    public double getMontant() {
        return super.getMontant() + montant;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + parking " + Format.montant(montant) + " DT";
    }
}
