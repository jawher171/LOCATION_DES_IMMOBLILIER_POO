package service;

import model.ActionRefuseeException;
import model.Administrateur;
import model.Client;
import model.Proprietaire;
import model.Role;
import model.Utilisateur;
import repository.UtilisateurRepository;

/** Inscription, connexion, déconnexion. Garde l'utilisateur courant (la « session »). */
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private Utilisateur utilisateurCourant;

    public AuthService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public Utilisateur inscrire(String nom, String prenom, String email, String motDePasse, Role role) {
        if (role == null) {
            throw new ActionRefuseeException("le rôle est obligatoire.");
        }
        if (utilisateurs.trouverParEmail(email) != null) {
            throw new ActionRefuseeException("un compte existe déjà avec l'adresse " + email + ".");
        }
        Utilisateur u = switch (role) {
            case CLIENT -> new Client(nom, prenom, email, motDePasse);
            case PROPRIETAIRE -> new Proprietaire(nom, prenom, email, motDePasse);
            case ADMINISTRATEUR -> new Administrateur(nom, prenom, email, motDePasse);
        };
        utilisateurs.ajouter(u);
        return u;
    }

    /** RG-01 : un compte suspendu ne peut pas se connecter. */
    public Utilisateur connecter(String email, String motDePasse) {
        Utilisateur u = utilisateurs.trouverParEmail(email);
        if (u == null || !u.seConnecter(email, motDePasse)) {
            throw new ActionRefuseeException("e-mail ou mot de passe incorrect.");
        }
        if (!u.estActif()) {
            throw new ActionRefuseeException("le compte de " + u.getPrenom() + " est suspendu.");
        }
        utilisateurCourant = u;
        return u;
    }

    public void deconnecter() {
        if (utilisateurCourant != null) {
            utilisateurCourant.seDeconnecter();
        }
        utilisateurCourant = null;
    }

    public Utilisateur getUtilisateurCourant() {
        return utilisateurCourant;
    }
}
