package model;

public class Appartement extends Logement {

    private final int etage;
    private final boolean ascenseur;

    public Appartement(String titre, String description, String adresse, String ville, double surface,
                       int nbPieces, int etage, boolean ascenseur) {
        super(titre, description, adresse, ville, surface, nbPieces);
        this.etage = etage;
        this.ascenseur = ascenseur;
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
