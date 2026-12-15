package repository;

import java.util.List;
import model.Annonce;
import model.CriteresRecherche;

public class AnnonceRepositoryMemoire extends RepositoryMemoire<Annonce> implements AnnonceRepository {

    @Override
    public List<Annonce> rechercher(CriteresRecherche criteres) {
        return filtrer(criteres::correspond);
    }

    @Override
    public List<Annonce> trouverParBien(int idBien) {
        return filtrer(a -> a.getBien().getId() == idBien);
    }

    @Override
    public List<Annonce> trouverParProprietaire(int idProprietaire) {
        return filtrer(a -> a.getProprietaire().getId() == idProprietaire);
    }
}
