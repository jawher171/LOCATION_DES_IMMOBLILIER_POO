package model;

/** Héritage sur plusieurs niveaux : BienImmobilier > Logement > Maison > Villa. */
public class Villa extends Maison {

    private final boolean garage;
    private final int nbChambres;

    public Villa(String titre, String description, String adresse, String ville, double surface,
                 int nbPieces, boolean jardin, boolean garage, int nbChambres) {
        super(titre, description, adresse, ville, surface, nbPieces, jardin);
        this.garage = garage;
        this.nbChambres = nbChambres;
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
