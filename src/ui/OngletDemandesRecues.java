package ui;

import factorymethod.Demande;
import model.Format;
import model.Utilisateur;
import service.Contexte;

/**
 * Propriétaire : demandes et offres reçues, Accepter / Refuser.
 * Branchement : TransactionService.demandesRecues et traiterDemande(u, id, accepter).
 * Le pattern State décide : une demande déjà traitée refuse la seconde décision,
 * et l'acceptation réserve l'annonce ; l'Observer notifie le client (panneau de droite).
 */
public class OngletDemandesRecues extends OngletTableau<Demande> {

    private static final long serialVersionUID = 1L;

    public OngletDemandesRecues(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Nature", "Client", "Annonce", "Prix (DT)", "Reçue le", "État", "État de l'annonce");
        ajouterAction("Accepter", d -> {
            ctx.getTransactionService().traiterDemande(utilisateur, d.getId(), true);
            Dialogues.info(this, Format.majuscule(d.getDesignation()) + " a été acceptée. Annonce : " + d.getAnnonce().getNomEtat());
        });
        ajouterAction("Refuser", d -> {
            ctx.getTransactionService().traiterDemande(utilisateur, d.getId(), false);
            Dialogues.info(this, Format.majuscule(d.getDesignation()) + " a été refusée.");
        });
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getTransactionService().demandesRecues(utilisateur), d -> new Object[] {
            d.getId(), d.getLibelle(), d.getClient(), d.getAnnonce().getBien().getTitre(),
            Format.montant(d.getAnnonce().getPrix()), d.getDateEnvoi(), d.getNomEtat(), d.getAnnonce().getNomEtat()
        });
    }
}
