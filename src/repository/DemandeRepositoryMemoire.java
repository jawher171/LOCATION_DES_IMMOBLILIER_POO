package repository;

import factorymethod.Demande;
import java.util.List;

public class DemandeRepositoryMemoire extends RepositoryMemoire<Demande> implements DemandeRepository {

    @Override
    public List<Demande> trouverParAnnonce(int idAnnonce) {
        return filtrer(d -> d.getAnnonce().getId() == idAnnonce);
    }

    @Override
    public List<Demande> trouverParClient(int idClient) {
        return filtrer(d -> d.getClient().getId() == idClient);
    }

    @Override
    public List<Demande> trouverParProprietaire(int idProprietaire) {
        return filtrer(d -> d.getAnnonce().getProprietaire().getId() == idProprietaire);
    }
}
