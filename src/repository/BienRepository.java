package repository;

import java.util.List;
import model.BienImmobilier;

public interface BienRepository extends Repository<BienImmobilier> {

    List<BienImmobilier> trouverParProprietaire(int idProprietaire);
}
