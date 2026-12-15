package state;

import model.ActionRefuseeException;
import model.ContratVente;
import model.TypeEvenement;

public class EnAttentePaiement implements EtatContratVente {

    /** Garde : le paiement du prix est confirmé. Effets : annonce Cloturee, les deux parties notifiées. */
    @Override
    public void conclure(ContratVente c) {
        if (!c.prixPaye()) {
            throw new ActionRefuseeException("le prix du contrat de vente n°" + c.getId() + " n'a pas encore été payé.");
        }
        c.getAnnonce().cloturer();
        c.setEtat(new Conclue());
        c.getDemande().notifierListeners(TypeEvenement.VENTE_CONCLUE);
    }

    /** Annulation avant le paiement : l'annonce repasse à Publiee. */
    @Override
    public void annuler(ContratVente c) {
        if (c.paiementEnCours()) {
            throw new ActionRefuseeException("un paiement attend la confirmation du propriétaire : la vente n°"
                    + c.getId() + " ne peut plus être annulée.");
        }
        c.getAnnonce().liberer();
        c.setEtat(new Annulee());
    }

    @Override
    public boolean autoriserPaiement() {
        return true;
    }

    @Override
    public String getNom() {
        return "EN_ATTENTE_PAIEMENT";
    }
}
