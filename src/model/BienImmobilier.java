package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Racine abstraite de la hiérarchie des biens. Pas d'état ici : la disponibilité
 * d'un bien se lit dans l'état de ses annonces (fiche 4.1).
 */
public abstract class BienImmobilier implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private String titre;
    private String description;
    private final String adresse;
    private final String ville;
    private double surface;
    private final List<String> photos = new ArrayList<>();
    private Proprietaire proprietaire;

    protected BienImmobilier(String titre, String description, String adresse, String ville, double surface) {
        verifierTexte(titre, "le titre");
        verifierTexte(ville, "la ville");
        verifierSurface(surface);
        this.id = ++compteur;
        this.titre = titre.trim();
        this.description = description == null ? "" : description.trim();
        this.adresse = adresse == null ? "" : adresse.trim();
        this.ville = ville.trim();
        this.surface = surface;
    }

    /** Chaque classe concrète donne son type : polymorphisme, aucun instanceof ailleurs. */
    public abstract TypeBien getType();

    /** Caractéristiques propres au type (étage, jardin, piscine...). */
    public abstract String getCaracteristiques();

    /** Chaque classe dit elle-même si elle est louable (Terrain redéfinit à false). */
    public boolean estLouable() {
        return true;
    }

    public boolean estVendable() {
        return true;
    }

    /**
     * Sert au filtre de recherche. Redéfinie dans Maison et Villa pour suivre l'héritage :
     * chercher « villa » trouve aussi les villas haut standing (point A.8 validé).
     */
    public boolean estDuType(TypeBien type) {
        return getType() == type;
    }

    public void modifier(String titre, String description, double surface) {
        verifierTexte(titre, "le titre");
        verifierSurface(surface);
        this.titre = titre.trim();
        this.description = description == null ? "" : description.trim();
        this.surface = surface;
    }

    public void ajouterPhoto(String chemin) {
        if (chemin != null && !chemin.isBlank()) {
            photos.add(chemin.trim());
        }
    }

    /** Visibilité paquetage : seul Proprietaire.ajouterBien() l'appelle. */
    void attribuerProprietaire(Proprietaire proprietaire) {
        if (this.proprietaire != null) {
            throw new ActionRefuseeException("le bien n°" + id + " a déjà un propriétaire.");
        }
        this.proprietaire = proprietaire;
    }

    private static void verifierTexte(String texte, String nomChamp) {
        if (texte == null || texte.isBlank()) {
            throw new ActionRefuseeException(nomChamp + " est obligatoire.");
        }
    }

    private static void verifierSurface(double surface) {
        if (surface <= 0) {
            throw new ActionRefuseeException("la surface doit être strictement positive.");
        }
    }

    protected static String ouiNon(boolean valeur) {
        return valeur ? "oui" : "non";
    }

    @Override
    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getVille() {
        return ville;
    }

    public double getSurface() {
        return surface;
    }

    public List<String> getPhotos() {
        return Collections.unmodifiableList(photos);
    }

    public Proprietaire getProprietaire() {
        return proprietaire;
    }

    @Override
    public String toString() {
        return titre + " - " + ville;
    }
}
