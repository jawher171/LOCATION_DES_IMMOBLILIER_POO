package builder;

import model.TypeBien;

public class Studio extends Logement {

    private final boolean meuble;

    /** Un studio a toujours une seule pièce. Construction : Builder.construireStudio(). */
    Studio(Builder b) {
        super(b, 1);
        this.meuble = b.meuble;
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
