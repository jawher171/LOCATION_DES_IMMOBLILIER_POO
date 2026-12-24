package model;

import builder.BienImmobilier;
import factorymethod.DemandeLocation;

public class AnnonceLocation extends Annonce {

    private final double loyerMensuel;

    public AnnonceLocation(BienImmobilier bien, double loyerMensuel) {
        super(verifier(bien, loyerMensuel));
        this.loyerMensuel = loyerMensuel;
    }

    /** RG-05 (bien louable) et RG-10 (loyer positif), vérifiées avant la création. */
    private static BienImmobilier verifier(BienImmobilier bien, double loyer) {
        if (bien == null) {
            throw new ActionRefuseeException("le bien est obligatoire.");
        }
        if (!bien.estLouable()) {
            throw new ActionRefuseeException("le bien n°" + bien.getId() + " (" + bien.getType() + ") n'est pas louable.");
        }
        if (loyer <= 0) {
            throw new ActionRefuseeException("le loyer doit être strictement positif.");
        }
        return bien;
    }

    @Override
    public double getPrix() {
        return loyerMensuel;
    }

    public double getLoyerMensuel() {
        return loyerMensuel;
    }

    @Override
    public TypeOffre getTypeOffre() {
        return TypeOffre.LOCATION;
    }

    @Override
    public DemandeLocation creerDemande(Client client) {
        return new DemandeLocation(client, this);
    }
}
