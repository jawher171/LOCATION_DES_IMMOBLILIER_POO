package builder;

import model.TypeBien;

public class Maison extends Logement {

    private final boolean jardin;

    /** Construction : Builder.construireMaison(). */
    Maison(Builder b) {
        super(b, b.nbPieces);
        this.jardin = b.jardin;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.MAISON;
    }

    /** Une villa est aussi une maison : le filtre « maison » la trouve. */
    @Override
    public boolean estDuType(TypeBien type) {
        return type == TypeBien.MAISON || super.estDuType(type);
    }

    @Override
    public String getCaracteristiques() {
        return super.getCaracteristiques() + ", jardin : " + ouiNon(jardin);
    }

    public boolean aJardin() {
        return jardin;
    }
}
