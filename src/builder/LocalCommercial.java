package builder;

import model.TypeBien;

public class LocalCommercial extends BienImmobilier {

    private final boolean vitrine;
    private final boolean parking;

    /** Construction : Builder.construireLocalCommercial(). */
    LocalCommercial(Builder b) {
        super(b);
        this.vitrine = b.vitrine;
        this.parking = b.parking;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.LOCAL_COMMERCIAL;
    }

    @Override
    public String getCaracteristiques() {
        return "vitrine : " + ouiNon(vitrine) + ", parking : " + ouiNon(parking);
    }

    public boolean aVitrine() {
        return vitrine;
    }

    public boolean aParking() {
        return parking;
    }
}
