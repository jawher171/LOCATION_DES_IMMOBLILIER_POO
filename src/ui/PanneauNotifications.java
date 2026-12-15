package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Utilisateur;

/**
 * Affiche la boîte de réception de l'utilisateur connecté.
 * Elle est remplie par l'Observer (NotifProprietaire, NotifClient) : l'interface ne fait que la lire.
 */
public class PanneauNotifications extends JPanel implements Onglet {

    private static final long serialVersionUID = 1L;

    private final transient Utilisateur utilisateur;
    private final DefaultListModel<String> modele = new DefaultListModel<>();

    public PanneauNotifications(Utilisateur utilisateur) {
        super(new BorderLayout());
        this.utilisateur = utilisateur;
        setBorder(BorderFactory.createTitledBorder("Notifications (les plus récentes en haut)"));
        setPreferredSize(new Dimension(330, 0));
        JList<String> liste = new JList<>(modele) {
            private static final long serialVersionUID = 1L;

            /** Infobulle : affiche la notification complète. */
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int index = locationToIndex(e.getPoint());
                return index < 0 ? null : modele.get(index);
            }
        };
        add(new JScrollPane(liste), BorderLayout.CENTER);
    }

    @Override
    public void rafraichir() {
        modele.clear();
        List<String> notifications = utilisateur.getNotifications();
        for (int i = notifications.size() - 1; i >= 0; i--) {
            modele.addElement(notifications.get(i));
        }
    }
}
