package ui;

import model.Annonce;
import model.Format;
import model.Utilisateur;
import service.Contexte;

/**
 * Administrateur : toutes les annonces, suppression d'une annonce.
 * Branchement : AdminService.listerAnnonces et supprimerAnnonce, qui passe par
 * Annonce.retirer() (State) : refusé si l'annonce est réservée (point A.6).
 */
public class OngletAnnoncesAdmin extends OngletTableau<Annonce> {

    private static final long serialVersionUID = 1L;

    public OngletAnnoncesAdmin(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Bien", "Propriétaire", "Offre", "Prix (DT)", "État");
        ajouterAction("Supprimer l'annonce", a -> ctx.getAdminService().supprimerAnnonce(utilisateur, a.getId()));
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getAdminService().listerAnnonces(utilisateur), a -> new Object[] {
            a.getId(), a.getBien().getTitre(), a.getProprietaire(), a.getTypeOffre().getLibelle(),
            Format.montant(a.getPrix()), a.getNomEtat()
        });
    }
}
