package model;

import java.text.Normalizer;
import java.util.Locale;

/** Petites fonctions de mise en forme partagées par la console et l'interface. */
public final class Format {

    private Format() {
    }

    /** 880.0 donne "880", 12.5 donne "12,50". */
    public static String montant(double valeur) {
        if (valeur == Math.rint(valeur)) {
            return String.valueOf((long) valeur);
        }
        return String.format(Locale.FRANCE, "%.2f", valeur);
    }

    /** Minuscules sans accents : "Espèces" donne "especes". */
    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(texte.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT);
    }

    /** "offre" donne "Offre". */
    public static String majuscule(String texte) {
        if (texte == null || texte.isEmpty()) {
            return texte;
        }
        return Character.toUpperCase(texte.charAt(0)) + texte.substring(1);
    }
}
