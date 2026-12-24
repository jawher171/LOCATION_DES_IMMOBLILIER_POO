package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import factorymethod.Demande;
import factorymethod.OffreAchat;
import java.time.LocalDate;
import java.util.Map;
import model.ActionRefuseeException;
import model.Annonce;
import org.junit.jupiter.api.Test;

/** Demandes (State + Observer) et contrôle des droits (RG-01, RG-04, RG-07). */
class DemandeEtDroitsTest {

    private final Scenario s = new Scenario();

    @Test
    void uneDemandeDemarreEnAttenteEtPrevientLeProprietaire() {
        Annonce vente = s.vendreVilla(350000);
        Demande d = s.ts().envoyerDemande(s.sara, vente.getId());
        assertTrue(d instanceof OffreAchat);                 // Factory Method : l'annonce de vente crée une offre
        assertEquals("EN_ATTENTE", d.getNomEtat());
        assertTrue(s.karim.getNotifications().get(0).startsWith("Nouvelle offre"));
    }

    @Test
    void acceptationEtRefusPrevenusAuClient() {
        Annonce location = s.louerAppartement(800);
        Demande d1 = s.ts().envoyerDemande(s.sara, location.getId());
        Demande d2 = s.ts().envoyerDemande(s.ali, location.getId());
        s.ts().traiterDemande(s.karim, d2.getId(), false);
        assertEquals("REFUSEE", d2.getNomEtat());
        assertEquals("PUBLIEE", location.getNomEtat());          // refuser ne change pas l'annonce
        s.ts().traiterDemande(s.karim, d1.getId(), true);
        assertEquals("ACCEPTEE", d1.getNomEtat());
        assertEquals("RESERVEE", location.getNomEtat());
        assertTrue(s.ali.getNotifications().contains("Votre demande n°" + d2.getId() + " a été refusée"));
        assertTrue(s.sara.getNotifications().contains("Votre demande n°" + d1.getId() + " a été acceptée"));
    }

    @Test
    void transitionsInterditesDesDemandes() {
        Annonce location = s.louerAppartement(800);
        Demande refusee = s.ts().envoyerDemande(s.sara, location.getId());
        s.ts().traiterDemande(s.karim, refusee.getId(), false);
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ts().traiterDemande(s.karim, refusee.getId(), true));     // Refusee -> Acceptee interdit
        assertEquals("la demande n°" + refusee.getId() + " est déjà REFUSEE.", e.getMessage());

        Demande acceptee = s.demandeAcceptee(s.vendreVilla(350000));
        assertThrows(ActionRefuseeException.class, () -> s.ts().traiterDemande(s.karim, acceptee.getId(), false));
    }

    @Test
    void seulLeProprietaireDuBienAccepteOuRefuse() {
        Demande d = s.ts().envoyerDemande(s.sara, s.louerAppartement(800).getId());
        assertThrows(ActionRefuseeException.class, () -> s.ts().traiterDemande(s.mounir, d.getId(), true));
        assertThrows(ActionRefuseeException.class, () -> s.ts().traiterDemande(s.sara, d.getId(), true));
        assertEquals("EN_ATTENTE", d.getNomEtat());
    }

    @Test
    void unUtilisateurNonConnecteNePeutPasEnvoyerDeDemande() {
        Annonce location = s.louerAppartement(800);
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ts().envoyerDemande(null, location.getId()));
        assertEquals("vous devez être connecté.", e.getMessage());
        assertThrows(ActionRefuseeException.class, () -> s.ts().envoyerDemande(s.karim, location.getId()));
    }

    @Test
    void unCompteSuspenduNePeutNiSeConnecterNiAgir() {
        s.ctx.getAdminService().suspendre(s.admin, s.sara.getId());
        assertThrows(ActionRefuseeException.class, () -> s.ctx.getAuthService().connecter("sara@test.tn", "sara123"));
        Annonce location = s.louerAppartement(800);
        assertThrows(ActionRefuseeException.class, () -> s.ts().envoyerDemande(s.sara, location.getId()));
        s.ctx.getAdminService().reactiver(s.admin, s.sara.getId());
        s.ctx.getAuthService().connecter("sara@test.tn", "sara123");
    }

    @Test
    void pasDeContratSansDemandeAcceptee() {
        Demande d = s.ts().envoyerDemande(s.sara, s.louerAppartement(800).getId());
        assertThrows(ActionRefuseeException.class, () -> s.ts().creerContrat(s.sara, d.getId(), "bancaire",
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 11, 30), Map.of()));
        s.ts().traiterDemande(s.karim, d.getId(), false);
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class, () -> s.ts().creerContrat(s.sara,
                d.getId(), "bancaire", LocalDate.of(2026, 12, 1), LocalDate.of(2027, 11, 30), Map.of()));
        assertTrue(e.getMessage().contains("REFUSEE"));
        assertNull(d.getContrat());
    }

    @Test
    void unSeulContratParDemandeEtSeulementPourSonClient() {
        Demande d = s.demandeAcceptee(s.vendreVilla(350000));
        assertThrows(ActionRefuseeException.class,
                () -> s.ts().creerContrat(s.ali, d.getId(), "bancaire", null, null, Map.of()));
        s.ts().creerContrat(s.sara, d.getId(), "bancaire", null, null, Map.of());
        assertThrows(ActionRefuseeException.class,
                () -> s.ts().creerContrat(s.sara, d.getId(), "bancaire", null, null, Map.of()));
    }
}
