package builder;

/** Regroupe les biens qui ont des pièces (appartement, studio, maison et ses sous-classes). */
public abstract class Logement extends BienImmobilier {

    private final int nbPieces;

    /** nbPieces est passé à part : un Studio impose 1 quelle que soit la valeur du Builder. */
    protected Logement(Builder b, int nbPieces) {
        super(b);
        this.nbPieces = nbPieces;
    }

    public int getNbPieces() {
        return nbPieces;
    }

    @Override
    public String getCaracteristiques() {
        return nbPieces + " pièce(s)";
    }
}
