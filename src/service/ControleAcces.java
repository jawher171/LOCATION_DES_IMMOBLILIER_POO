package service;

import model.ActionRefuseeException;
import model.Administrateur;
import model.Client;
import model.Proprietaire;
import model.Utilisateur;

/** Contrôle des accès commun aux services (RG-01 : être connecté avec un compte actif). */
final class ControleAcces {

    private ControleAcces() {
    }

    static Utilisateur exigerConnecte(Utilisateur u) {
        if (u == null) {
            throw new ActionRefuseeException("vous devez être connecté.");
        }
        if (!u.estActif()) {
            throw new ActionRefuseeException("le compte de " + u.getPrenom() + " est suspendu.");
        }
        return u;
    }

    static Client exigerClient(Utilisateur u) {
        exigerConnecte(u);
        if (u instanceof Client client) {
            return client;
        }
        throw new ActionRefuseeException("cette action est réservée aux clients.");
    }

    static Proprietaire exigerProprietaire(Utilisateur u) {
        exigerConnecte(u);
        if (u instanceof Proprietaire proprietaire) {
            return proprietaire;
        }
        throw new ActionRefuseeException("cette action est réservée aux propriétaires.");
    }

    static Administrateur exigerAdministrateur(Utilisateur u) {
        exigerConnecte(u);
        if (u instanceof Administrateur admin) {
            return admin;
        }
        throw new ActionRefuseeException("cette action est réservée à l'administrateur.");
    }
}
