package observer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import factorymethod.Demande;
import java.util.ArrayList;
import java.util.List;
import model.Annonce;
import org.junit.jupiter.api.Test;
import service.Scenario;

/** Observer : cycle de vie des abonnements (séance 9, étape 4). */
class ObservateurDemandeTest {

    private final Scenario s = new Scenario();

    @Test
    void desabonnementRespecte() {
        Annonce location = s.louerAppartement(800);
        Demande d1 = s.ts().envoyerDemande(s.sara, location.getId());
        Demande d2 = s.ts().envoyerDemande(s.ali, location.getId());
        List<EvenementDemande> recus = new ArrayList<>();
        ObservateurDemande espion = recus::add;                 // espion : method reference

        d1.abonner(espion);
        s.ts().traiterDemande(s.karim, d1.getId(), false);     // 1 événement reçu
        d1.desabonner(espion);
        d2.abonner(espion);
        d2.desabonner(espion);
        s.ts().traiterDemande(s.karim, d2.getId(), false);     // plus rien

        assertEquals(1, recus.size());
        assertEquals(TypeEvenement.DEMANDE_REFUSEE, recus.get(0).type());
        assertEquals(d1, recus.get(0).demande());
    }

    @Test
    void seDesabonnerPendantUneNotificationNeLeveRien() {
        Annonce location = s.louerAppartement(800);
        Demande d = s.ts().envoyerDemande(s.sara, location.getId());
        List<EvenementDemande> recus = new ArrayList<>();
        d.abonner(new ObservateurDemande() {
            @Override
            public void reagir(EvenementDemande evt) {
                recus.add(evt);
                d.desabonner(this);                            // désabonnement pendant la boucle
            }
        });

        assertDoesNotThrow(() -> s.ts().traiterDemande(s.karim, d.getId(), true));
        assertEquals(1, recus.size());
    }

    @Test
    void ajouterUneReactionNeModifiePasLeSujet() {
        Annonce location = s.louerAppartement(800);
        Demande d = s.ts().envoyerDemande(s.sara, location.getId());
        int[] compteur = {0};
        d.abonner(evt -> compteur[0]++);                       // nouvel abonné en lambda (OCP)

        s.ts().traiterDemande(s.karim, d.getId(), true);

        assertEquals(1, compteur[0]);
        assertEquals(1, s.sara.getNotifications().size());     // NotifClient a toujours réagi
    }
}
