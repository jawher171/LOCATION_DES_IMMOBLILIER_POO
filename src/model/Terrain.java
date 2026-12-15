package model;

public class Terrain extends BienImmobilier {

    private final boolean constructible;
    private final boolean viabilise;

    public Terrain(String titre, String description, String adresse, String ville, double surface,
                   boolean constructible, boolean viabilise) {
        super(titre, description, adresse, ville, surface);
        this.constructible = constructible;
        this.viabilise = viabilise;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.TERRAIN;
    }

    /** Un terrain ne peut être que vendu (fiche 1.1). */
    @Override
    public boolean estLouable() {
        return false;
    }

    @Override
    public String getCaracteristiques() {
        return "constructible : " + ouiNon(constructible) + ", viabilisé : " + ouiNon(viabilise);
    }

    public boolean estConstructible() {
        return constructible;
    }

    public boolean estViabilise() {
        return viabilise;
    }
}
