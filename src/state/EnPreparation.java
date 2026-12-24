package state;

import model.ActionRefuseeException;
import templatemethod.ContratLocation;

public class EnPreparation implements EtatContratLocation {

    /** Garde : dates et loyer valides, mode de paiement choisi. Effet : l'annonce passe à Cloturee. */
    @Override
    public void activer(ContratLocation c) {
        if (!c.datesValides()) {
            throw new ActionRefuseeException("les dates du contrat n°" + c.getId() + " ne sont pas valides.");
        }
        if (c.getMontant() <= 0) {
            throw new ActionRefuseeException("le loyer du contrat n°" + c.getId() + " doit être strictement positif.");
        }
        if (c.getStrategie() == null) {
            throw new ActionRefuseeException("aucun mode de paiement n'a été choisi pour le contrat n°" + c.getId() + ".");
        }
        c.getAnnonce().cloturer();
        c.setEtat(new Actif());
    }

    @Override
    public void expirer(ContratLocation c) {
        throw new ActionRefuseeException("le contrat n°" + c.getId() + " n'est pas encore actif.");
    }

    /** Résiliation avant activation : l'annonce repasse à Publiee. */
    @Override
    public void resilier(ContratLocation c) {
        c.getAnnonce().liberer();
        c.setEtat(new Resilie());
    }

    @Override
    public boolean autoriserPaiement() {
        return false;
    }

    @Override
    public String getNom() {
        return "EN_PREPARATION";
    }
}
