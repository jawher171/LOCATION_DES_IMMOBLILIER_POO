package staticfactory;

import builder.BienImmobilier;
import java.util.Map;
import model.ActionRefuseeException;
import model.Format;
import model.TypeBien;

/**
 * Fabrique statique (séance 6, « Fabrique statique » : création nommée et contrôlée).
 * Elle traduit les données saisies (texte) en un BienImmobilier : elle lit la Map,
 * remplit un BienImmobilier.Builder (pattern Builder), puis choisit la bonne méthode
 * construireXxx() selon le TypeBien. Le reste du code demande un TypeBien et reçoit un BienImmobilier.
 * Attention : ce n'est PAS le Factory Method du GoF (lui, c'est Demande.creerContrat()).
 * Entorse OCP assumée : ajouter un type de bien = une classe + une ligne dans ce switch.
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
        BienImmobilier.Builder builder = new BienImmobilier.Builder(
                donnees.get("titre"), donnees.get("ville"), nombre(donnees, "surface", -1))
                .description(donnees.get("description"))
                .adresse(donnees.get("adresse"))
                .nbPieces(entier(donnees, "nbPieces", 1))
                .etage(entier(donnees, "etage", 0))
                .ascenseur(booleen(donnees, "ascenseur"))
                .meuble(booleen(donnees, "meuble"))
                .jardin(booleen(donnees, "jardin"))
                .garage(booleen(donnees, "garage"))
                .nbChambres(entier(donnees, "nbChambres", 1))
                .piscine(booleen(donnees, "piscine"))
                .domotique(booleen(donnees, "domotique"))
                .vueMer(booleen(donnees, "vueMer"))
                .constructible(booleen(donnees, "constructible"))
                .viabilise(booleen(donnees, "viabilise"))
                .vitrine(booleen(donnees, "vitrine"))
                .parking(booleen(donnees, "parking"));

        return switch (type) {
            case APPARTEMENT -> builder.construireAppartement();
            case STUDIO -> builder.construireStudio();
            case MAISON -> builder.construireMaison();
            case VILLA -> builder.construireVilla();
            case VILLA_HAUT_STANDING -> builder.construireVillaHautStanding();
            case TERRAIN -> builder.construireTerrain();
            case LOCAL_COMMERCIAL -> builder.construireLocalCommercial();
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
