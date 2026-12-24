package ui;

import factorymethod.Demande;
import model.Format;
import model.Utilisateur;
import service.Contexte;

/**
 * Client : mes demandes et offres avec leur état (EN_ATTENTE, ACCEPTEE, REFUSEE).
 * Branchement : TransactionService.demandesDuClient(u). Lecture seule.
 */
public class OngletMesDemandes extends OngletTableau<Demande> {

    private static final long serialVersionUID = 1L;

    public OngletMesDemandes(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Nature", "Annonce", "Prix (DT)", "Envoyée le", "État", "Contrat");
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getTransactionService().demandesDuClient(utilisateur), d -> new Object[] {
            d.getId(), d.getLibelle(), d.getAnnonce().getBien().getTitre(), Format.montant(d.getAnnonce().getPrix()),
            d.getDateEnvoi(), d.getNomEtat(), d.getContrat() == null ? "-" : "n°" + d.getContrat().getId()
        });
    }
}
