package service;

import java.util.List;
import model.ActionRefuseeException;
import model.Administrateur;
import model.Annonce;
import model.Utilisateur;
import repository.AnnonceRepository;
import repository.UtilisateurRepository;

/** Ajouté au diagramme (point A.2 validé) : actions de l'administrateur. */
public class AdminService {

    private final UtilisateurRepository utilisateurs;
    private final AnnonceRepository annonces;

    public AdminService(UtilisateurRepository utilisateurs, AnnonceRepository annonces) {
        this.utilisateurs = utilisateurs;
        this.annonces = annonces;
    }

    public List<Utilisateur> listerUtilisateurs(Utilisateur u) {
        ControleAcces.exigerAdministrateur(u);
        return utilisateurs.trouverTous();
    }

    public List<Annonce> listerAnnonces(Utilisateur u) {
        ControleAcces.exigerAdministrateur(u);
        return annonces.trouverTous();
    }

    public Utilisateur suspendre(Utilisateur u, int idUtilisateur) {
        Administrateur admin = ControleAcces.exigerAdministrateur(u);
        Utilisateur cible = trouverUtilisateur(idUtilisateur);
        admin.suspendreCompte(cible);
        return cible;
    }

    public Utilisateur reactiver(Utilisateur u, int idUtilisateur) {
        Administrateur admin = ControleAcces.exigerAdministrateur(u);
        Utilisateur cible = trouverUtilisateur(idUtilisateur);
        admin.reactiverCompte(cible);
        return cible;
    }

    /** Annonce non conforme : passe par retirer(), donc refusée si l'annonce est réservée. */
    public Annonce supprimerAnnonce(Utilisateur u, int idAnnonce) {
        Administrateur admin = ControleAcces.exigerAdministrateur(u);
        Annonce annonce = annonces.trouverParId(idAnnonce);
        if (annonce == null) {
            throw new ActionRefuseeException("l'annonce n°" + idAnnonce + " n'existe pas.");
        }
        admin.supprimerAnnonce(annonce);
        return annonce;
    }

    private Utilisateur trouverUtilisateur(int id) {
        Utilisateur cible = utilisateurs.trouverParId(id);
        if (cible == null) {
            throw new ActionRefuseeException("l'utilisateur n°" + id + " n'existe pas.");
        }
        return cible;
    }
}
