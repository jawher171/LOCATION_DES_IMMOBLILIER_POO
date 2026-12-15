package repository;

import model.Utilisateur;

public interface UtilisateurRepository extends Repository<Utilisateur> {

    /** Renvoie null si aucun compte n'a cet e-mail. */
    Utilisateur trouverParEmail(String email);
}
