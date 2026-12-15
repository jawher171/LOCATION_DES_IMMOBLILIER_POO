package model;

public class VillaHautStanding extends Villa {

    private final boolean piscine;
    private final boolean domotique;
    private final boolean vueMer;

    public VillaHautStanding(String titre, String description, String adresse, String ville, double surface,
                             int nbPieces, boolean jardin, boolean garage, int nbChambres,
                             boolean piscine, boolean domotique, boolean vueMer) {
        super(titre, description, adresse, ville, surface, nbPieces, jardin, garage, nbChambres);
        this.piscine = piscine;
        this.domotique = domotique;
        this.vueMer = vueMer;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.VILLA_HAUT_STANDING;
    }

    @Override
    public String getCaracteristiques() {
        return super.getCaracteristiques() + ", piscine : " + ouiNon(piscine)
                + ", domotique : " + ouiNon(domotique) + ", vue mer : " + ouiNon(vueMer);
    }

    public boolean aPiscine() {
        return piscine;
    }

    public boolean aDomotique() {
        return domotique;
    }

    public boolean aVueMer() {
        return vueMer;
    }
}
