package ui;

import model.Utilisateur;
import service.Contexte;

/**
 * Administrateur : liste des comptes, suspendre / réactiver.
 * Branchement : AdminService.listerUtilisateurs, suspendre, reactiver.
 * Un compte suspendu ne peut plus se connecter (RG-01, vérifié par AuthService).
 */
public class OngletUtilisateurs extends OngletTableau<Utilisateur> {

    private static final long serialVersionUID = 1L;

    public OngletUtilisateurs(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Nom", "Prénom", "E-mail", "Rôle", "Statut");
        ajouterAction("Suspendre", cible -> ctx.getAdminService().suspendre(utilisateur, cible.getId()));
        ajouterAction("Réactiver", cible -> ctx.getAdminService().reactiver(utilisateur, cible.getId()));
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getAdminService().listerUtilisateurs(utilisateur), x -> new Object[] {
            x.getId(), x.getNom(), x.getPrenom(), x.getEmail(), x.getRole().getLibelle(), x.getStatut()
        });
    }
}
