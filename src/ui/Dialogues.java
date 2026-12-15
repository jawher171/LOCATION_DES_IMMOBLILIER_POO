package ui;

import java.awt.Component;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import model.ActionRefuseeException;

/**
 * Affiche les refus du métier avec le même message qu'en console : « Refusé : ... ».
 * L'interface ne vérifie aucune règle elle-même : elle appelle le service et affiche
 * ce que le métier répond.
 */
public final class Dialogues {

    private Dialogues() {
    }

    /** Exécute l'action ; si le métier refuse, affiche le refus et renvoie false. */
    public static boolean executer(Component parent, Runnable action) {
        try {
            action.run();
            return true;
        } catch (ActionRefuseeException e) {
            JOptionPane.showMessageDialog(parent, "Refusé : " + e.getMessage(), "Action refusée", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException e) {
            erreur(parent, "Date invalide : utilisez le format AAAA-MM-JJ (exemple : 2026-12-01).");
        } catch (NumberFormatException e) {
            erreur(parent, "Nombre invalide : vérifiez les montants saisis.");
        }
        return false;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Saisie invalide", JOptionPane.ERROR_MESSAGE);
    }

    /** Vrai si une ligne est sélectionnée, sinon affiche une invitation à sélectionner. */
    public static boolean selectionRequise(Component parent, Object selection) {
        if (selection == null) {
            info(parent, "Sélectionnez d'abord une ligne.");
            return false;
        }
        return true;
    }
}
