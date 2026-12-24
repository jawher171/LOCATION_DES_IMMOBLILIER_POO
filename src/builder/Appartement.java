package builder;

import model.TypeBien;

public class Appartement extends Logement {

    private final int etage;
    private final boolean ascenseur;

    /** Pas public : on construit par new BienImmobilier.Builder(...).construireAppartement(). */
    Appartement(Builder b) {
        super(b, b.nbPieces);
        this.etage = b.etage;
        this.ascenseur = b.ascenseur;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.APPARTEMENT;
    }

    @Override
    public String getCaracteristiques() {
        return super.getCaracteristiques() + ", étage " + etage + ", ascenseur : " + ouiNon(ascenseur);
    }

    public int getEtage() {
        return etage;
    }

    public boolean aAscenseur() {
        return ascenseur;
    }
}
