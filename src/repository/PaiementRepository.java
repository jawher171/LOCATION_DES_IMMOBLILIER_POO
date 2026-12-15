package repository;

import java.util.List;
import model.Paiement;

public interface PaiementRepository extends Repository<Paiement> {

    List<Paiement> trouverParContrat(int idContrat);
}
