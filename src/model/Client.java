package model;

import factorymethod.Demande;

public class Client extends Utilisateur {

    public Client(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse, Role.CLIENT);
    }

    /**
     * L'annonce fabrique elle-même la bonne demande (DemandeLocation ou OffreAchat) :
     * aucun test sur le type d'offre ici, c'est du polymorphisme.
     * La recherche et la consultation passent par RechercheService et TransactionService.
     */
    public Demande envoyerDemande(Annonce annonce) {
        if (annonce == null) {
            throw new ActionRefuseeException("l'annonce est obligatoire.");
        }
        return annonce.creerDemande(this);
    }
}
