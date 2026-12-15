package model;

public class Administrateur extends Utilisateur {

    public Administrateur(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse, Role.ADMINISTRATEUR);
    }

    public void suspendreCompte(Utilisateur utilisateur) {
        if (utilisateur == this) {
            throw new ActionRefuseeException("un administrateur ne peut pas suspendre son propre compte.");
        }
        utilisateur.setStatut(StatutCompte.SUSPENDU);
    }

    public void reactiverCompte(Utilisateur utilisateur) {
        utilisateur.setStatut(StatutCompte.ACTIF);
    }

    /**
     * Point A.6 validé : la suppression passe par retirer(), donc l'état de
     * l'annonce décide (une annonce Reservee refuse d'être retirée).
     */
    public void supprimerAnnonce(Annonce annonce) {
        annonce.retirer();
    }
}
