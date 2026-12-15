package repository;

import java.util.List;
import model.Annonce;
import model.CriteresRecherche;

public interface AnnonceRepository extends Repository<Annonce> {

    List<Annonce> rechercher(CriteresRecherche criteres);

    /** Ajoutée au diagramme : sert à RG-06 (une seule annonce active par bien). */
    List<Annonce> trouverParBien(int idBien);

    List<Annonce> trouverParProprietaire(int idProprietaire);
}
