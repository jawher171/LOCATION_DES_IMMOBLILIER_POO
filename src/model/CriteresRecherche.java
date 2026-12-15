package model;

/** Filtres de recherche ; un critère à null est ignoré. Seules les annonces Publiee sont retenues. */
public class CriteresRecherche {

    private final TypeOffre typeOffre;
    private final String ville;
    private final Double prixMin;
    private final Double prixMax;
    private final TypeBien typeBien;

    public CriteresRecherche(TypeOffre typeOffre, String ville, Double prixMin, Double prixMax, TypeBien typeBien) {
        if (prixMin != null && prixMax != null && prixMin > prixMax) {
            throw new ActionRefuseeException("le prix minimum dépasse le prix maximum.");
        }
        this.typeOffre = typeOffre;
        this.ville = ville == null || ville.isBlank() ? null : ville.trim();
        this.prixMin = prixMin;
        this.prixMax = prixMax;
        this.typeBien = typeBien;
    }

    public static CriteresRecherche toutes() {
        return new CriteresRecherche(null, null, null, null, null);
    }

    public boolean correspond(Annonce annonce) {
        if (!annonce.estPubliee()) {
            return false;
        }
        if (typeOffre != null && annonce.getTypeOffre() != typeOffre) {
            return false;
        }
        if (ville != null && !Format.normaliser(annonce.getBien().getVille()).equals(Format.normaliser(ville))) {
            return false;
        }
        if (prixMin != null && annonce.getPrix() < prixMin) {
            return false;
        }
        if (prixMax != null && annonce.getPrix() > prixMax) {
            return false;
        }
        return typeBien == null || annonce.getBien().estDuType(typeBien);
    }
}
