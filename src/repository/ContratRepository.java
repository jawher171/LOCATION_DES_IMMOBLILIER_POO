package repository;

import java.util.List;
import templatemethod.Contrat;

public interface ContratRepository extends Repository<Contrat> {

    List<Contrat> trouverParClient(int idClient);

    List<Contrat> trouverParProprietaire(int idProprietaire);

    /** Sert à RG-06 : un bien loué ne peut pas être mis en vente. */
    List<Contrat> trouverParBien(int idBien);
}
