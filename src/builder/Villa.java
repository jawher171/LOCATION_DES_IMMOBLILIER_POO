package builder;

import model.TypeBien;

/** Héritage sur plusieurs niveaux : BienImmobilier > Logement > Maison > Villa. */
public class Villa extends Maison {

    private final boolean garage;
    private final int nbChambres;

    /** Construction : Builder.construireVilla(). */
    Villa(Builder b) {
        super(b);
        this.garage = b.garage;
        this.nbChambres = b.nbChambres;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.VILLA;
    }

    @Override
    public boolean estDuType(TypeBien type) {
        return type == TypeBien.VILLA || super.estDuType(type);
    }

    @Override
    public String getCaracteristiques() {
        return super.getCaracteristiques() + ", garage : " + ouiNon(garage) + ", " + nbChambres + " chambre(s)";
    }

    public boolean aGarage() {
        return garage;
    }

    public int getNbChambres() {
        return nbChambres;
    }
}
