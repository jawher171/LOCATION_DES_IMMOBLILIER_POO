package repository;

import java.util.List;
import model.Utilisateur;

public class UtilisateurRepositoryMemoire extends RepositoryMemoire<Utilisateur> implements UtilisateurRepository {

    @Override
    public Utilisateur trouverParEmail(String email) {
        if (email == null) {
            return null;
        }
        List<Utilisateur> trouves = filtrer(u -> u.getEmail().equalsIgnoreCase(email.trim()));
        return trouves.isEmpty() ? null : trouves.get(0);
    }
}
