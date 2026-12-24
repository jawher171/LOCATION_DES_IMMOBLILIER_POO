package repository;

import builder.BienImmobilier;
import java.util.List;

public class BienRepositoryMemoire extends RepositoryMemoire<BienImmobilier> implements BienRepository {

    @Override
    public List<BienImmobilier> trouverParProprietaire(int idProprietaire) {
        return filtrer(b -> b.getProprietaire() != null && b.getProprietaire().getId() == idProprietaire);
    }
}
