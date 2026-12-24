package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import factorymethod.Demande;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import model.ActionRefuseeException;
import model.Paiement;
import model.StatutPaiement;
import org.junit.jupiter.api.Test;
import strategy.PaymentStrategy;
import templatemethod.Contrat;
import templatemethod.ContratLocation;
import templatemethod.ContratVente;

/** Contrats (State, Template Method, Decorator) et paiements (Strategy). */
class ContratEtPaiementTest {

    private final Scenario s = new Scenario();

    /** Stratégie « espion » : compte combien de fois on lui délègue un paiement. */
    private static class StrategieEspion implements PaymentStrategy {
        int appels = 0;

        @Override
        public Paiement payer(Contrat contrat, double montant) {
            appels++;
            return new Paiement(contrat, montant, "TEST", "espion");
        }

        @Override
        public boolean valider(Paiement paiement) {
            return true;
        }

        @Override
        public String getNomMode() {
            return "Espion";
        }
    }

    // ---------- création ----------

    @Test
    void contratRejeteSiLaDateDeFinPrecedeLeDebut() {
        Demande d = s.demandeAcceptee(s.louerAppartement(800));
        assertThrows(ActionRefuseeException.class, () -> s.ts().creerContrat(s.sara, d.getId(), "bancaire",
                LocalDate.of(2027, 1, 1), LocalDate.of(2026, 1, 1), Map.of()));
        assertThrows(ActionRefuseeException.class, () -> s.ts().creerContrat(s.sara, d.getId(), "bancaire",
                null, null, Map.of()));
    }

    @Test
    void tarifCumuleDUneLocation() {
        Map<String, Double> options = new LinkedHashMap<>();
        options.put("charges", 50.0);
        options.put("parking", 30.0);
        ContratLocation c = s.contratLocation("bancaire", options);
        assertEquals(880, c.getMontant(), 0.001);
        assertEquals("EN_PREPARATION", c.getNomEtat());
    }

    @Test
    void uneOptionEstRefuseeSurUnContratDeVente() {
        Demande d = s.demandeAcceptee(s.vendreVilla(350000));
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ts().creerContrat(s.sara, d.getId(), "bancaire", null, null, Map.of("charges", 50.0)));
        assertTrue(e.getMessage().contains("ne concernent que la location"));
    }

    // ---------- Template Method : l'autorisation passe avant la stratégie ----------

    @Test
    void paiementRefuseAvantToutAppelALaStrategieSiLocationNonActive() {
        Demande d = s.demandeAcceptee(s.louerAppartement(800));
        StrategieEspion espion = new StrategieEspion();
        Contrat c = d.creerContrat(espion, Map.of());            // contrat EN_PREPARATION
        assertThrows(ActionRefuseeException.class, c::payer);
        assertEquals(0, espion.appels);
    }

    @Test
    void paiementRefuseAvantToutAppelALaStrategieSiVenteDejaConclue() {
        Demande d = s.demandeAcceptee(s.vendreVilla(350000));
        StrategieEspion espion = new StrategieEspion();
        ContratVente c = (ContratVente) d.creerContrat(espion, Map.of());
        c.payer();                                                // conclut la vente
        assertEquals("CONCLUE", c.getNomEtat());
        assertThrows(ActionRefuseeException.class, c::payer);
        assertEquals(1, espion.appels);
    }

    // ---------- Strategy : un mode par contrat ----------

    @Test
    void unPaiementAvecUnAutreModeEstRefuse() {
        ContratLocation c = s.contratLocationActif("bancaire");
        ActionRefuseeException e = assertThrows(ActionRefuseeException.class,
                () -> s.ts().enregistrerPaiement(s.sara, c.getId(), "especes"));
        assertEquals("le contrat n°" + c.getId() + " se règle uniquement en mode Bancaire.", e.getMessage());
        assertTrue(c.getHistorique().isEmpty());
    }

    @Test
    void unPaiementEnEspecesResteEnAttenteJusquALaConfirmationDuProprietaire() {
        ContratLocation c = s.contratLocationActif("especes");
        Paiement p = s.ts().enregistrerPaiement(s.sara, c.getId(), null);
        assertEquals(StatutPaiement.EN_ATTENTE, p.getStatut());
        assertThrows(ActionRefuseeException.class, () -> s.ts().confirmerEspeces(s.mounir, p.getId()));
        s.ts().confirmerEspeces(s.karim, p.getId());
        assertEquals(StatutPaiement.CONFIRME, p.getStatut());
        assertThrows(ActionRefuseeException.class, () -> s.ts().confirmerEspeces(s.karim, p.getId()));
    }

    // ---------- conséquences de la confirmation ----------

    @Test
    void laConfirmationDuPaiementDUneVenteConclutClotureEtNotifie() {
        ContratVente c = s.contratVente("cryptomonnaie");
        Paiement p = s.ts().enregistrerPaiement(s.sara, c.getId(), null);
        assertEquals(StatutPaiement.CONFIRME, p.getStatut());
        assertEquals(350000, p.getMontant(), 0.001);
        assertEquals("CONCLUE", c.getNomEtat());
        assertEquals("CLOTUREE", c.getAnnonce().getNomEtat());
        assertTrue(s.karim.getNotifications().stream().anyMatch(n -> n.startsWith("Vente conclue")));
        assertTrue(s.sara.getNotifications().stream().anyMatch(n -> n.startsWith("Achat conclu")));
    }

    @Test
    void venteEnEspecesUnSeulPaiementPuisConclusionALaConfirmation() {
        ContratVente c = s.contratVente("especes");
        Paiement p = s.ts().enregistrerPaiement(s.sara, c.getId(), "especes");
        assertEquals("EN_ATTENTE_PAIEMENT", c.getNomEtat());
        assertThrows(ActionRefuseeException.class, () -> s.ts().enregistrerPaiement(s.sara, c.getId(), null));
        assertThrows(ActionRefuseeException.class, () -> s.ts().annulerVente(s.sara, c.getId()));
        s.ts().confirmerEspeces(s.karim, p.getId());
        assertEquals("CONCLUE", c.getNomEtat());
    }

    @Test
    void laConfirmationDUneMensualiteNeChangePasLEtatDeLaLocation() {
        ContratLocation c = s.contratLocationActif("bancaire");
        Paiement p1 = s.ts().enregistrerPaiement(s.sara, c.getId(), null);
        Paiement p2 = s.ts().enregistrerPaiement(s.sara, c.getId(), "bancaire");
        assertEquals(StatutPaiement.CONFIRME, p1.getStatut());
        assertEquals(StatutPaiement.CONFIRME, p2.getStatut());
        assertEquals("ACTIF", c.getNomEtat());
        assertEquals(2, s.ts().historique(s.sara, c.getId()).size());
    }

    // ---------- State des contrats ----------

    @Test
    void cycleDuContratDeLocation() {
        ContratLocation c = s.contratLocation("bancaire", Map.of());
        assertThrows(ActionRefuseeException.class, () -> s.ts().expirerContrat(s.sara, c.getId()));
        s.ts().activerContrat(s.sara, c.getId());
        assertEquals("ACTIF", c.getNomEtat());
        assertEquals("CLOTUREE", c.getAnnonce().getNomEtat());
        assertThrows(ActionRefuseeException.class, () -> s.ts().activerContrat(s.sara, c.getId()));
        assertThrows(ActionRefuseeException.class, () -> s.ts().expirerContrat(s.sara, c.getId()));  // fin pas atteinte
        s.ts().resilierContrat(s.karim, c.getId());
        assertEquals("RESILIE", c.getNomEtat());
        assertThrows(ActionRefuseeException.class, () -> s.ts().enregistrerPaiement(s.sara, c.getId(), null));
        assertThrows(ActionRefuseeException.class, c.getAnnonce()::liberer);                        // Cloturee : final
    }

    @Test
    void unContratDontLaDateDeFinEstPasseePeutExpirer() {
        Demande d = s.demandeAcceptee(s.louerAppartement(800));
        ContratLocation c = (ContratLocation) s.ts().creerContrat(s.sara, d.getId(), "bancaire",
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31), Map.of());
        s.ts().activerContrat(s.sara, c.getId());
        s.ts().expirerContrat(s.karim, c.getId());
        assertEquals("EXPIRE", c.getNomEtat());
        assertThrows(ActionRefuseeException.class, () -> s.ts().enregistrerPaiement(s.sara, c.getId(), null));
    }

    @Test
    void lAnnonceRedevientPublieeSiLeContratEstAnnule() {
        ContratLocation location = s.contratLocation("bancaire", Map.of());
        s.ts().resilierContrat(s.sara, location.getId());           // avant activation
        assertEquals("PUBLIEE", location.getAnnonce().getNomEtat());

        ContratVente vente = s.contratVente("bancaire");
        s.ts().annulerVente(s.sara, vente.getId());
        assertEquals("ANNULEE", vente.getNomEtat());
        assertEquals("PUBLIEE", vente.getAnnonce().getNomEtat());
        assertThrows(ActionRefuseeException.class, () -> s.ts().enregistrerPaiement(s.sara, vente.getId(), null));
    }

    @Test
    void seulesLesPartiesConsultentUnContrat() {
        ContratLocation c = s.contratLocationActif("bancaire");
        assertThrows(ActionRefuseeException.class, () -> s.ts().historique(s.ali, c.getId()));
        assertThrows(ActionRefuseeException.class, () -> s.ts().enregistrerPaiement(s.ali, c.getId(), null));
    }
}
