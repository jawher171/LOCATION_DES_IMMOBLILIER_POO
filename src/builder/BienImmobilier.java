package builder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.ActionRefuseeException;
import model.Identifiable;
import model.Proprietaire;
import model.TypeBien;

/**
 * Racine abstraite de la hiérarchie des biens. Pas d'état ici : la disponibilité
 * d'un bien se lit dans l'état de ses annonces (fiche 4.1).
 * Pattern Builder : un bien se construit avec la classe imbriquée Builder (en bas du fichier).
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

    /** Constructeur réservé aux sous-classes : la seule porte d'entrée est le Builder (déjà validé). */
    protected BienImmobilier(Builder b) {
        this.id = ++compteur;
        this.titre = b.titre.trim();
        this.description = b.description == null ? "" : b.description.trim();
        this.adresse = b.adresse == null ? "" : b.adresse.trim();
        this.ville = b.ville.trim();
        this.surface = b.surface;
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

    /** public car Proprietaire est dans le paquetage model ; seul Proprietaire.ajouterBien() doit l'appeler. */
    public void attribuerProprietaire(Proprietaire proprietaire) {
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

    /**
     * Pattern Builder (séance 6) : remplace les constructeurs télescopiques
     * (VillaHautStanding en avait 12 paramètres positionnels).
     * - titre, ville et surface sont requis : ils passent par le constructeur du Builder ;
     * - les autres caractéristiques sont optionnelles et se donnent par méthodes fluides ;
     * - chaque construireXxx() valide AVANT de livrer : aucun bien invalide ne peut exister.
     * Un seul Builder pour toute la hiérarchie : les sous-classes partagent la plupart des champs.
     * Ses champs sont visibles dans le paquetage builder pour que chaque sous-classe lise les siens.
     */
    public static class Builder {
        // requis
        final String titre;
        final String ville;
        final double surface;
        // optionnels (valeurs par défaut)
        String description;
        String adresse;
        int nbPieces = 1;
        int etage = 0;
        boolean ascenseur;
        boolean meuble;
        boolean jardin;
        boolean garage;
        int nbChambres = 1;
        boolean piscine;
        boolean domotique;
        boolean vueMer;
        boolean constructible;
        boolean viabilise;
        boolean vitrine;
        boolean parking;

        public Builder(String titre, String ville, double surface) {
            this.titre = titre;
            this.ville = ville;
            this.surface = surface;
        }

        public Builder description(String d) { this.description = d;   return this; }
        public Builder adresse(String a)     { this.adresse = a;       return this; }
        public Builder nbPieces(int n)       { this.nbPieces = n;      return this; }
        public Builder etage(int e)          { this.etage = e;         return this; }
        public Builder ascenseur(boolean v)  { this.ascenseur = v;     return this; }
        public Builder meuble(boolean v)     { this.meuble = v;        return this; }
        public Builder jardin(boolean v)     { this.jardin = v;        return this; }
        public Builder garage(boolean v)     { this.garage = v;        return this; }
        public Builder nbChambres(int n)     { this.nbChambres = n;    return this; }
        public Builder piscine(boolean v)    { this.piscine = v;       return this; }
        public Builder domotique(boolean v)  { this.domotique = v;     return this; }
        public Builder vueMer(boolean v)     { this.vueMer = v;        return this; }
        public Builder constructible(boolean v) { this.constructible = v; return this; }
        public Builder viabilise(boolean v)  { this.viabilise = v;     return this; }
        public Builder vitrine(boolean v)    { this.vitrine = v;       return this; }
        public Builder parking(boolean v)    { this.parking = v;       return this; }

        public Appartement construireAppartement() {
            verifierLogement();
            return new Appartement(this);
        }

        public Studio construireStudio() {
            verifierCommun();
            return new Studio(this);
        }

        public Maison construireMaison() {
            verifierLogement();
            return new Maison(this);
        }

        public Villa construireVilla() {
            verifierVilla();
            return new Villa(this);
        }

        public VillaHautStanding construireVillaHautStanding() {
            verifierVilla();
            return new VillaHautStanding(this);
        }

        public Terrain construireTerrain() {
            verifierCommun();
            return new Terrain(this);
        }

        public LocalCommercial construireLocalCommercial() {
            verifierCommun();
            return new LocalCommercial(this);
        }

        // ----- validation centralisée -----

        private void verifierCommun() {
            verifierTexte(titre, "le titre");
            verifierTexte(ville, "la ville");
            verifierSurface(surface);
        }

        private void verifierLogement() {
            verifierCommun();
            if (nbPieces < 1) {
                throw new ActionRefuseeException("un logement a au moins une pièce.");
            }
        }

        private void verifierVilla() {
            verifierLogement();
            if (nbChambres < 1) {
                throw new ActionRefuseeException("une villa a au moins une chambre.");
            }
        }
    }
}
