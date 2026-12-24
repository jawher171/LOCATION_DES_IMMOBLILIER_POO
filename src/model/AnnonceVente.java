package model;

import builder.BienImmobilier;
import factorymethod.OffreAchat;

public class AnnonceVente extends Annonce {

    private final double prixVente;

    public AnnonceVente(BienImmobilier bien, double prixVente) {
        super(verifier(bien, prixVente));
        this.prixVente = prixVente;
    }

    /** RG-05 (bien vendable) et RG-10 (prix positif). */
    private static BienImmobilier verifier(BienImmobilier bien, double prix) {
        if (bien == null) {
            throw new ActionRefuseeException("le bien est obligatoire.");
        }
        if (!bien.estVendable()) {
            throw new ActionRefuseeException("le bien n°" + bien.getId() + " (" + bien.getType() + ") n'est pas vendable.");
        }
        if (prix <= 0) {
            throw new ActionRefuseeException("le prix de vente doit être strictement positif.");
        }
        return bien;
    }

    @Override
    public double getPrix() {
        return prixVente;
    }

    public double getPrixVente() {
        return prixVente;
    }

    @Override
    public TypeOffre getTypeOffre() {
        return TypeOffre.VENTE;
    }

    @Override
    public OffreAchat creerDemande(Client client) {
        return new OffreAchat(client, this);
    }
}
