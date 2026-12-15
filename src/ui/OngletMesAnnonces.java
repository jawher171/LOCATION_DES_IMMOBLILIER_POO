package ui;

import model.Annonce;
import model.Format;
import model.Utilisateur;
import service.Contexte;

/**
 * Propriétaire : mes annonces avec leur état (PUBLIEE, RESERVEE, CLOTUREE, RETIREE).
 * Branchement : BienService.mesAnnonces et retirerAnnonce (refusé par l'état si réservée).
 * La publication se fait depuis « Mes biens ».
 */
public class OngletMesAnnonces extends OngletTableau<Annonce> {

    private static final long serialVersionUID = 1L;

    public OngletMesAnnonces(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Bien", "Offre", "Prix (DT)", "Publiée le", "État");
        ajouterAction("Retirer l'annonce", a -> {
            ctx.getBienService().retirerAnnonce(utilisateur, a.getId());
            Dialogues.info(this, "Annonce n°" + a.getId() + " : " + a.getNomEtat());
        });
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getBienService().mesAnnonces(utilisateur), a -> new Object[] {
            a.getId(), a.getBien().getTitre(), a.getTypeOffre().getLibelle(), Format.montant(a.getPrix()),
            a.getDatePublication(), a.getNomEtat()
        });
    }
}
