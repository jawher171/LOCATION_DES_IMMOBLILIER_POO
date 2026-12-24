package repository;

import java.util.List;
import templatemethod.Contrat;

public class ContratRepositoryMemoire extends RepositoryMemoire<Contrat> implements ContratRepository {

    @Override
    public List<Contrat> trouverParClient(int idClient) {
        return filtrer(c -> c.getClient().getId() == idClient);
    }

    @Override
    public List<Contrat> trouverParProprietaire(int idProprietaire) {
        return filtrer(c -> c.getProprietaire().getId() == idProprietaire);
    }

    @Override
    public List<Contrat> trouverParBien(int idBien) {
        return filtrer(c -> c.getBien().getId() == idBien);
    }
}
