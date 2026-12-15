package model;

public enum TypeOffre {
    LOCATION("Location"),
    VENTE("Vente");

    private final String libelle;

    TypeOffre(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
