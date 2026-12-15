package model;

public class Maison extends Logement {

    private final boolean jardin;

    public Maison(String titre, String description, String adresse, String ville, double surface,
                  int nbPieces, boolean jardin) {
        super(titre, description, adresse, ville, surface, nbPieces);
        this.jardin = jardin;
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
