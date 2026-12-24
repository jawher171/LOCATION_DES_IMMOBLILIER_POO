package repository;

import factorymethod.Demande;
import java.util.List;

public interface DemandeRepository extends Repository<Demande> {

    List<Demande> trouverParAnnonce(int idAnnonce);

    List<Demande> trouverParClient(int idClient);

    /** Demandes reçues par un propriétaire (sur ses biens). */
    List<Demande> trouverParProprietaire(int idProprietaire);
}
