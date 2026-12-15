package model;

import java.util.Locale;

/** Les sept types de biens que la BienFactory sait créer. */
public enum TypeBien {
    APPARTEMENT("Appartement"),
    STUDIO("Studio"),
    MAISON("Maison"),
    VILLA("Villa"),
    VILLA_HAUT_STANDING("Villa haut standing"),
    TERRAIN("Terrain"),
    LOCAL_COMMERCIAL("Local commercial");

    private final String libelle;

    TypeBien(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Lit un type saisi au clavier : "villa", "villa-haut-standing", "local commercial"... */
    public static TypeBien depuisTexte(String texte) {
        String cle = Format.normaliser(texte).toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (TypeBien type : values()) {
            if (type.name().equals(cle)) {
                return type;
            }
        }
        throw new ActionRefuseeException("type de bien inconnu : « " + texte + " ».");
    }

    @Override
    public String toString() {
        return libelle;
    }
}
