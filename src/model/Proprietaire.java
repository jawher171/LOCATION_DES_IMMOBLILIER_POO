package model;

import builder.BienImmobilier;
import factorymethod.Demande;
import java.util.Map;
import staticfactory.BienFactory;

/**
 * Le propriétaire ne gère que ses propres biens (RG-02) : chaque méthode
 * commence par verifierPossede().
 */
public class Proprietaire extends Utilisateur {

    public Proprietaire(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse, Role.PROPRIETAIRE);
    }

    /** La BienFactory choisit la classe concrète ; on ne connaît que BienImmobilier. */
    public BienImmobilier ajouterBien(TypeBien type, Map<String, String> donnees) {
        BienImmobilier bien = BienFactory.creerBien(type, donnees);
        bien.attribuerProprietaire(this);
        return bien;
    }

    public void modifierBien(BienImmobilier bien, String titre, String description, double surface) {
        verifierPossede(bien);
        bien.modifier(titre, description, surface);
    }

    /** RG-05 et RG-10 sont vérifiées par le constructeur de l'annonce. */
    public AnnonceLocation publierLocation(BienImmobilier bien, double loyer) {
        verifierPossede(bien);
        return new AnnonceLocation(bien, loyer);
    }

    public AnnonceVente publierVente(BienImmobilier bien, double prix) {
        verifierPossede(bien);
        return new AnnonceVente(bien, prix);
    }

    public void retirerAnnonce(Annonce annonce) {
        verifierPossede(annonce.getBien());
        annonce.retirer();
    }

    /** RG-04 : seul le propriétaire du bien décide ; l'état de la demande fait le reste. */
    public void accepterDemande(Demande demande) {
        verifierPossede(demande.getAnnonce().getBien());
        demande.accepter();
    }

    public void refuserDemande(Demande demande) {
        verifierPossede(demande.getAnnonce().getBien());
        demande.refuser();
    }

    /** Un paiement en espèces reste EN_ATTENTE tant que le propriétaire ne l'a pas confirmé. */
    public void confirmerEspeces(Paiement paiement) {
        verifierPossede(paiement.getContrat().getBien());
        paiement.getContrat().confirmerPaiement(paiement);
    }

    public boolean possede(BienImmobilier bien) {
        return bien != null && bien.getProprietaire() == this;
    }

    public void verifierPossede(BienImmobilier bien) {
        if (!possede(bien)) {
            throw new ActionRefuseeException("vous n'êtes pas le propriétaire du bien n°" + bien.getId() + ".");
        }
    }
}
