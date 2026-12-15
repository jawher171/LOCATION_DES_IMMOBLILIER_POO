package ui;

import javax.swing.JFrame;
import model.Utilisateur;
import service.Contexte;

/** Fenêtre unique : écran de connexion, puis espace propre au rôle de l'utilisateur. */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Contexte ctx;

    public FenetrePrincipale(Contexte ctx) {
        super("Gestion immobilière - location et vente");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setLocationRelativeTo(null);
        afficherConnexion();
    }

    public final void afficherConnexion() {
        setContentPane(new PanneauConnexion(this, ctx));
        revalidate();
        repaint();
    }

    public void afficherEspace(Utilisateur utilisateur) {
        setContentPane(new PanneauEspace(this, ctx, utilisateur));
        revalidate();
        repaint();
    }
}
