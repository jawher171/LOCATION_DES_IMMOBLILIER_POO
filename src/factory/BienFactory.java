package factory;

import java.util.Map;
import model.ActionRefuseeException;
import model.Appartement;
import model.BienImmobilier;
import model.Format;
import model.LocalCommercial;
import model.Maison;
import model.Studio;
import model.Terrain;
import model.TypeBien;
import model.Villa;
import model.VillaHautStanding;

/**
 * Pattern Factory : seul endroit du programme qui fait « new Appartement(...) », « new Villa(...) »...
 * Le reste du code demande un TypeBien et reçoit un BienImmobilier.
 * Ajouter un type de bien = une classe + une ligne dans ce switch.
 *
 * Clés communes de « donnees » : titre, description, adresse, ville, surface.
 * Clés propres : nbPieces, etage, ascenseur, meuble, jardin, garage, nbChambres,
 * piscine, domotique, vueMer, constructible, viabilise, vitrine, parking.
 */
public final class BienFactory {

    private BienFactory() {
    }

    public static BienImmobilier creerBien(TypeBien type, Map<String, String> donnees) {
        if (type == null) {
            throw new ActionRefuseeException("type de bien inconnu.");
        }
        if (donnees == null) {
            throw new ActionRefuseeException("les données du bien sont obligatoires.");
        }
        String titre = donnees.get("titre");
        String description = donnees.get("description");
        String adresse = donnees.get("adresse");
        String ville = donnees.get("ville");
        double surface = nombre(donnees, "surface", -1);

        return switch (type) {
            case APPARTEMENT -> new Appartement(titre, description, adresse, ville, surface,
                    entier(donnees, "nbPieces", 1), entier(donnees, "etage", 0), booleen(donnees, "ascenseur"));
            case STUDIO -> new Studio(titre, description, adresse, ville, surface, booleen(donnees, "meuble"));
            case MAISON -> new Maison(titre, description, adresse, ville, surface,
                    entier(donnees, "nbPieces", 1), booleen(donnees, "jardin"));
            case VILLA -> new Villa(titre, description, adresse, ville, surface,
                    entier(donnees, "nbPieces", 1), booleen(donnees, "jardin"),
                    booleen(donnees, "garage"), entier(donnees, "nbChambres", 1));
            case VILLA_HAUT_STANDING -> new VillaHautStanding(titre, description, adresse, ville, surface,
                    entier(donnees, "nbPieces", 1), booleen(donnees, "jardin"),
                    booleen(donnees, "garage"), entier(donnees, "nbChambres", 1),
                    booleen(donnees, "piscine"), booleen(donnees, "domotique"), booleen(donnees, "vueMer"));
            case TERRAIN -> new Terrain(titre, description, adresse, ville, surface,
                    booleen(donnees, "constructible"), booleen(donnees, "viabilise"));
            case LOCAL_COMMERCIAL -> new LocalCommercial(titre, description, adresse, ville, surface,
                    booleen(donnees, "vitrine"), booleen(donnees, "parking"));
        };
    }

    private static double nombre(Map<String, String> donnees, String cle, double defaut) {
        String valeur = donnees.get(cle);
        if (valeur == null || valeur.isBlank()) {
            return defaut;
        }
        try {
            return Double.parseDouble(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ActionRefuseeException("valeur numérique invalide pour « " + cle + " » : " + valeur + ".");
        }
    }

    private static int entier(Map<String, String> donnees, String cle, int defaut) {
        String valeur = donnees.get(cle);
        if (valeur == null || valeur.isBlank()) {
            return defaut;
        }
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            throw new ActionRefuseeException("nombre entier invalide pour « " + cle + " » : " + valeur + ".");
        }
    }

    private static boolean booleen(Map<String, String> donnees, String cle) {
        String valeur = Format.normaliser(donnees.get(cle));
        return valeur.equals("oui") || valeur.equals("o") || valeur.equals("true") || valeur.equals("1");
    }
}
