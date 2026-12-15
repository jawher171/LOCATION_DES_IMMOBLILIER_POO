package repository;

import java.util.List;
import model.Paiement;

public class PaiementRepositoryMemoire extends RepositoryMemoire<Paiement> implements PaiementRepository {

    @Override
    public List<Paiement> trouverParContrat(int idContrat) {
        return filtrer(p -> p.getContrat().getId() == idContrat);
    }
}
