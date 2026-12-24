package service;

import builder.BienImmobilier;
import java.util.HashMap;
import java.util.Map;
import model.Role;
import model.TypeBien;
import model.Utilisateur;

/**
 * Jeu de démonstration chargé au lancement (console et interface).
 * Comptes : admin@immo.tn / admin123, karim@immo.tn / karim123,
 *           sara@immo.tn / sara123, ali@immo.tn / ali123.
 * Biens n°1 à 7 (le n°7 est la villa haut standing de Hammamet) ;
 * annonces n°1 à 3 ; la commande « publier-vente 7 350000 » crée donc l'annonce n°4.
 */
public final class DonneesDemo {

    private DonneesDemo() {
    }

    public static Contexte creerContexte() {
        Contexte ctx = new Contexte();
        AuthService auth = ctx.getAuthService();
        auth.inscrire("Admin", "Admin", "admin@immo.tn", "admin123", Role.ADMINISTRATEUR);
        Utilisateur karim = auth.inscrire("Ben Salah", "Karim", "karim@immo.tn", "karim123", Role.PROPRIETAIRE);
        auth.inscrire("Trabelsi", "Sara", "sara@immo.tn", "sara123", Role.CLIENT);
        auth.inscrire("Gharbi", "Ali", "ali@immo.tn", "ali123", Role.CLIENT);

        BienService biens = ctx.getBienService();
        BienImmobilier appartement = biens.ajouterBien(karim, TypeBien.APPARTEMENT, donnees(
                "titre", "Appartement S+2", "description", "Lumineux, proche de la plage",
                "adresse", "12 rue de la Corniche", "ville", "Sousse", "surface", "95",
                "nbPieces", "3", "etage", "2", "ascenseur", "oui"));
        BienImmobilier studio = biens.ajouterBien(karim, TypeBien.STUDIO, donnees(
                "titre", "Studio meublé", "adresse", "5 avenue Habib Bourguiba", "ville", "Tunis",
                "surface", "35", "meuble", "oui"));
        biens.ajouterBien(karim, TypeBien.MAISON, donnees(
                "titre", "Maison avec jardin", "adresse", "Route de Gremda", "ville", "Sfax",
                "surface", "160", "nbPieces", "5", "jardin", "oui"));
        BienImmobilier terrain = biens.ajouterBien(karim, TypeBien.TERRAIN, donnees(
                "titre", "Terrain constructible", "adresse", "Zone Mrezga", "ville", "Nabeul",
                "surface", "500", "constructible", "oui", "viabilise", "oui"));
        biens.ajouterBien(karim, TypeBien.LOCAL_COMMERCIAL, donnees(
                "titre", "Local commercial", "adresse", "Rue de Marseille", "ville", "Tunis",
                "surface", "80", "vitrine", "oui", "parking", "non"));
        biens.ajouterBien(karim, TypeBien.VILLA, donnees(
                "titre", "Villa avec garage", "adresse", "Khezama Est", "ville", "Sousse",
                "surface", "250", "nbPieces", "6", "jardin", "oui", "garage", "oui", "nbChambres", "4"));
        biens.ajouterBien(karim, TypeBien.VILLA_HAUT_STANDING, donnees(
                "titre", "Villa haut standing", "description", "Piscine et vue mer",
                "adresse", "Yasmine Hammamet", "ville", "Hammamet", "surface", "420",
                "nbPieces", "8", "jardin", "oui", "garage", "oui", "nbChambres", "5",
                "piscine", "oui", "domotique", "oui", "vueMer", "oui"));

        biens.publierLocation(karim, studio.getId(), 450);          // annonce n°1
        biens.publierVente(karim, terrain.getId(), 120000);         // annonce n°2
        biens.publierLocation(karim, appartement.getId(), 800);     // annonce n°3
        return ctx;
    }

    /** Construit une Map à partir de couples clé, valeur. */
    public static Map<String, String> donnees(String... clesValeurs) {
        Map<String, String> donnees = new HashMap<>();
        for (int i = 0; i + 1 < clesValeurs.length; i += 2) {
            donnees.put(clesValeurs[i], clesValeurs[i + 1]);
        }
        return donnees;
    }
}
