package model;

/** Regroupe les biens qui ont des pièces (appartement, studio, maison et ses sous-classes). */
public abstract class Logement extends BienImmobilier {

    private final int nbPieces;

    protected Logement(String titre, String description, String adresse, String ville, double surface, int nbPieces) {
        super(titre, description, adresse, ville, surface);
        if (nbPieces < 1) {
            throw new ActionRefuseeException("un logement a au moins une pièce.");
        }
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
