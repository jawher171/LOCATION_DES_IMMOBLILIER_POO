package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UtilisateurTest {

    @Test
    void leMotDePasseNEstJamaisStockeEnClair() {
        Client sara = new Client("Trabelsi", "Sara", "sara@test.tn", "sara123");
        assertNotEquals("sara123", sara.getMotDePasseHache());
        assertFalse(sara.getMotDePasseHache().contains("sara123"));
        assertEquals(64, sara.getMotDePasseHache().length());       // SHA-256 en hexadécimal
        assertEquals(Utilisateur.hacher("sara123"), sara.getMotDePasseHache());
    }

    @Test
    void seConnecterCompareLesEmpreintes() {
        Client sara = new Client("Trabelsi", "Sara", "sara@test.tn", "sara123");
        assertTrue(sara.seConnecter("sara@test.tn", "sara123"));
        assertFalse(sara.seConnecter("sara@test.tn", "mauvais"));
    }
}
