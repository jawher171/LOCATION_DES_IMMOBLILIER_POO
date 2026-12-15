package service;

import java.util.List;
import model.Annonce;
import model.CriteresRecherche;
import repository.AnnonceRepository;

/** Recherche parmi les annonces publiées. */
public class RechercheService {

    private final AnnonceRepository annonces;

    public RechercheService(AnnonceRepository annonces) {
        this.annonces = annonces;
    }

    public List<Annonce> rechercher(CriteresRecherche criteres) {
        return annonces.rechercher(criteres == null ? CriteresRecherche.toutes() : criteres);
    }
}
