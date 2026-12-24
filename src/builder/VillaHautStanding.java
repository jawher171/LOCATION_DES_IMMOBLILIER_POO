package builder;

import model.TypeBien;

public class VillaHautStanding extends Villa {

    private final boolean piscine;
    private final boolean domotique;
    private final boolean vueMer;

    /** Construction : Builder.construireVillaHautStanding() (avant : 12 paramètres positionnels). */
    VillaHautStanding(Builder b) {
        super(b);
        this.piscine = b.piscine;
        this.domotique = b.domotique;
        this.vueMer = b.vueMer;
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
