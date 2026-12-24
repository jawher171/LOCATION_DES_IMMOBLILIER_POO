package repository;

import builder.BienImmobilier;
import java.util.List;

public interface BienRepository extends Repository<BienImmobilier> {

    List<BienImmobilier> trouverParProprietaire(int idProprietaire);
}
