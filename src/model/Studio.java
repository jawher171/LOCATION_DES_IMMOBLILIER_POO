package model;

public class Studio extends Logement {

    private final boolean meuble;

    /** Un studio a toujours une seule pièce. */
    public Studio(String titre, String description, String adresse, String ville, double surface, boolean meuble) {
        super(titre, description, adresse, ville, surface, 1);
        this.meuble = meuble;
    }

    @Override
    public TypeBien getType() {
        return TypeBien.STUDIO;
    }

    @Override
    public String getCaracteristiques() {
        return super.getCaracteristiques() + ", meublé : " + ouiNon(meuble);
    }

    public boolean estMeuble() {
        return meuble;
    }
}
