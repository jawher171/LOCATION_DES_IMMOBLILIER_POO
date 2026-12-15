package model;

public class LocalCommercial extends BienImmobilier {

    private final boolean vitrine;
    private final boolean parking;

    public LocalCommercial(String titre, String description, String adresse, String ville, double surface,
                           boolean vitrine, boolean parking) {
        super(titre, description, adresse, ville, surface);
        this.vitrine = vitrine;
        this.parking = parking;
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
