package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import model.Utilisateur;
import service.Contexte;

/** Espace de l'utilisateur connecté : en-tête, onglets selon le rôle, notifications à droite. */
public class PanneauEspace extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient List<Onglet> onglets = new ArrayList<>();
    private final JTabbedPane tabs = new JTabbedPane();
    private final PanneauNotifications notifications;

    public PanneauEspace(FenetrePrincipale fenetre, Contexte ctx, Utilisateur u) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel titre = new JLabel("Connecté : " + u + " (" + u.getRole().getLibelle() + ")");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 15f));
        JButton deconnexion = new JButton("Déconnexion");
        deconnexion.addActionListener(e -> {
            ctx.getAuthService().deconnecter();
            fenetre.afficherConnexion();
        });
        JPanel entete = new JPanel(new BorderLayout());
        entete.add(titre, BorderLayout.WEST);
        entete.add(deconnexion, BorderLayout.EAST);
        add(entete, BorderLayout.NORTH);

        switch (u.getRole()) {
            case CLIENT -> {
                ajouter("Rechercher", new OngletRecherche(this, ctx, u));
                ajouter("Mes demandes", new OngletMesDemandes(this, ctx, u));
                ajouter("Nouveau contrat", new OngletNouveauContrat(this, ctx, u));
                ajouter("Mes contrats", new OngletContrats(this, ctx, u, true));
            }
            case PROPRIETAIRE -> {
                ajouter("Mes biens", new OngletMesBiens(this, ctx, u));
                ajouter("Mes annonces", new OngletMesAnnonces(this, ctx, u));
                ajouter("Demandes reçues", new OngletDemandesRecues(this, ctx, u));
                ajouter("Contrats et paiements", new OngletContrats(this, ctx, u, false));
            }
            case ADMINISTRATEUR -> {
                ajouter("Utilisateurs", new OngletUtilisateurs(this, ctx, u));
                ajouter("Annonces", new OngletAnnoncesAdmin(this, ctx, u));
            }
        }
        add(tabs, BorderLayout.CENTER);

        notifications = new PanneauNotifications(u);
        add(notifications, BorderLayout.EAST);

        tabs.addChangeListener(e -> rafraichirTout());
        rafraichirTout();
    }

    private <T extends JPanel & Onglet> void ajouter(String titre, T onglet) {
        tabs.addTab(titre, onglet);
        onglets.add(onglet);
    }

    /** Relit toutes les données (appelée après chaque action et à chaque changement d'onglet). */
    public void rafraichirTout() {
        for (Onglet onglet : onglets) {
            onglet.rafraichir();
        }
        notifications.rafraichir();
    }
}
