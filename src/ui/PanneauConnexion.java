package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.Utilisateur;
import service.Contexte;

/**
 * Écran de connexion. Branchement : AuthService.connecter(email, mdp).
 * Un compte suspendu est refusé par le service (RG-01) et le refus s'affiche tel quel.
 */
public class PanneauConnexion extends JPanel {

    private static final long serialVersionUID = 1L;

    public PanneauConnexion(FenetrePrincipale fenetre, Contexte ctx) {
        super(new GridBagLayout());
        JTextField email = new JTextField(22);
        JPasswordField motDePasse = new JPasswordField(22);

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 8, 8));
        formulaire.add(new JLabel("E-mail :"));
        formulaire.add(email);
        formulaire.add(new JLabel("Mot de passe :"));
        formulaire.add(motDePasse);

        ActionListener connecter = e -> {
            Utilisateur[] connecte = new Utilisateur[1];
            boolean ok = Dialogues.executer(this, () ->
                    connecte[0] = ctx.getAuthService().connecter(email.getText(), new String(motDePasse.getPassword())));
            if (ok) {
                fenetre.afficherEspace(connecte[0]);
            }
        };
        JButton boutonConnexion = new JButton("Se connecter");
        boutonConnexion.addActionListener(connecter);
        motDePasse.addActionListener(connecter);

        // Raccourcis pour la démonstration en classe : remplissent les champs.
        JPanel demo = new JPanel(new GridLayout(0, 1, 4, 4));
        demo.setBorder(BorderFactory.createTitledBorder("Comptes de démonstration"));
        String[][] comptes = {
            {"Karim (propriétaire)", "karim@immo.tn", "karim123"},
            {"Sara (cliente)", "sara@immo.tn", "sara123"},
            {"Ali (client)", "ali@immo.tn", "ali123"},
            {"Administrateur", "admin@immo.tn", "admin123"}
        };
        for (String[] compte : comptes) {
            JButton remplir = new JButton(compte[0]);
            remplir.addActionListener(e -> {
                email.setText(compte[1]);
                motDePasse.setText(compte[2]);
            });
            demo.add(remplir);
        }

        JLabel titre = new JLabel("Connexion", JLabel.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 18f));

        JPanel carte = new JPanel(new BorderLayout(10, 10));
        carte.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        carte.add(titre, BorderLayout.NORTH);
        carte.add(formulaire, BorderLayout.CENTER);
        JPanel bas = new JPanel(new BorderLayout(10, 10));
        bas.add(boutonConnexion, BorderLayout.NORTH);
        bas.add(demo, BorderLayout.CENTER);
        carte.add(bas, BorderLayout.SOUTH);
        add(carte);
    }
}
