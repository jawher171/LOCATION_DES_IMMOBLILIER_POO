package builder;

import model.TypeBien;

public class Terrain extends BienImmobilier {

    private final boolean constructible;
    private final boolean viabilise;

    /** Construction : Builder.construireTerrain(). */
    Terrain(Builder b) {
        super(b);
        this.constructible = b.constructible;
        this.viabilise = b.viabilise;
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
