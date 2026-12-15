package model;

/** Rôle d'un utilisateur (la sous-classe Client, Proprietaire ou Administrateur le porte aussi). */
public enum Role {
    ADMINISTRATEUR("Administrateur"),
    PROPRIETAIRE("Propriétaire"),
    CLIENT("Client");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
