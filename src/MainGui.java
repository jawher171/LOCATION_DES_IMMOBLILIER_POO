import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.DonneesDemo;
import ui.FenetrePrincipale;

/**
 * Point d'entrée de la version graphique (Swing).
 * Services, repositories et données de démonstration sont créés une seule fois ici,
 * exactement comme dans MainConsole : les deux interfaces partagent le même métier.
 */
public class MainGui {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Look and feel par défaut si celui du système n'est pas disponible.
            }
            new FenetrePrincipale(DonneesDemo.creerContexte()).setVisible(true);
        });
    }
}
