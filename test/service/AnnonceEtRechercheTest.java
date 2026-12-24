package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import factorymethod.Demande;
import java.util.List;
import model.ActionRefuseeException;
import model.Annonce;
import model.CriteresRecherche;
import model.TypeBien;
import model.TypeOffre;
import org.junit.jupiter.api.Test;

/** Annonces (RG-02, RG-05, RG-06, RG-10) et recherche. */
class AnnonceEtRechercheTest {

    private final Scenario s = new Scenario();

    private List<Annonce> rechercher(TypeOffre offre, String ville, Double min, Double max, TypeBien type) {
        return s.ctx.getRechercheService().rechercher(new CriteresRecherche(offre, ville, min, max, type));
    }

    @Test
    void unTerrainNePeutPasEtreMisEnLocation() {
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ctx.getBienService().publierLocation(s.karim, s.terrain.getId(), 500));
        assertTrue(e.getMessage().contains("n'est pas louable"));
        s.ctx.getBienService().publierVente(s.karim, s.terrain.getId(), 120000);   // la vente reste possible
    }

    @Test
    void loyerEtPrixStrictementPositifs() {
        assertThrows(ActionRefuseeException.class, () -> s.louerAppartement(0));
        assertThrows(ActionRefuseeException.class, () -> s.vendreVilla(-1));
    }

    @Test
    void unProprietaireNeGereQueSesBiens() {
        assertThrows(ActionRefuseeException.class,
                () -> s.ctx.getBienService().publierLocation(s.mounir, s.appartement.getId(), 800));
    }

    @Test
    void uneSeuleAnnonceActiveParBien() {
        s.louerAppartement(800);
        assertThrows(ActionRefuseeException.class,
                () -> s.ctx.getBienService().publierVente(s.karim, s.appartement.getId(), 200000));
    }

    @Test
    void unBienLoueNePeutPasEtreMisEnVente() {
        s.contratLocationActif("bancaire");     // annonce clôturée, contrat de location actif
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ctx.getBienService().publierVente(s.karim, s.appartement.getId(), 200000));
        assertTrue(e.getMessage().contains("est loué"));
    }

    @Test
    void laRechercheRespecteTousLesCriteres() {
        Annonce location = s.louerAppartement(800);
        Annonce vente = s.vendreVilla(350000);
        Annonce terrain = s.ctx.getBienService().publierVente(s.karim, s.terrain.getId(), 120000);

        assertEquals(List.of(location), rechercher(TypeOffre.LOCATION, null, null, null, null));
        assertEquals(List.of(vente, terrain), rechercher(TypeOffre.VENTE, null, null, null, null));
        assertEquals(List.of(vente), rechercher(null, "hammamet", null, null, null));
        assertEquals(List.of(terrain), rechercher(null, null, 100000.0, 200000.0, null));
        assertEquals(List.of(vente), rechercher(TypeOffre.VENTE, "Hammamet", 200000.0, 400000.0, TypeBien.VILLA));
        assertEquals(List.of(vente), rechercher(null, null, null, null, TypeBien.MAISON));
    }

    @Test
    void laRechercheNeMontreQueLesAnnoncesPubliees() {
        Annonce location = s.louerAppartement(800);
        s.demandeAcceptee(location);                                    // l'annonce passe à RESERVEE
        assertTrue(rechercher(null, null, null, null, null).isEmpty());
    }

    @Test
    void uneAnnonceReserveeRefuseUneNouvelleDemande() {
        Annonce location = s.louerAppartement(800);
        Demande d = s.demandeAcceptee(location);
        assertEquals("RESERVEE", location.getNomEtat());
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ts().envoyerDemande(s.ali, location.getId()));
        assertTrue(e.getMessage().contains("RESERVEE"));
        assertEquals("ACCEPTEE", d.getNomEtat());
    }

    @Test
    void uneAnnonceReserveeNePeutPasEtreRetireeNiSupprimeeParLAdmin() {
        Annonce location = s.louerAppartement(800);
        s.demandeAcceptee(location);
        assertThrows(ActionRefuseeException.class, () -> s.ctx.getBienService().retirerAnnonce(s.karim, location.getId()));
        assertThrows(ActionRefuseeException.class, () -> s.ctx.getAdminService().supprimerAnnonce(s.admin, location.getId()));
    }

    @Test
    void uneAnnonceRetireeEstUnEtatFinal() {
        Annonce location = s.louerAppartement(800);
        s.ctx.getAdminService().supprimerAnnonce(s.admin, location.getId());
        assertEquals("RETIREE", location.getNomEtat());
        assertThrows(ActionRefuseeException.class, location::reserver);
        assertThrows(ActionRefuseeException.class, () -> s.ts().envoyerDemande(s.sara, location.getId()));
    }
}
