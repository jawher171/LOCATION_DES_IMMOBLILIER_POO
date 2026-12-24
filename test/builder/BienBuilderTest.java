package builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import model.ActionRefuseeException;
import org.junit.jupiter.api.Test;

/** Builder : construction fluide, valeurs par défaut et validation centralisée (séance 6). */
class BienBuilderTest {

    @Test
    void construitUneVillaHautStandingLisible() {
        VillaHautStanding villa = new BienImmobilier.Builder("Villa", "Hammamet", 420)
                .nbPieces(6)
                .nbChambres(4)
                .jardin(true)
                .piscine(true)
                .vueMer(true)
                .construireVillaHautStanding();

        assertEquals(6, villa.getNbPieces());
        assertEquals(4, villa.getNbChambres());
        assertTrue(villa.aPiscine() && villa.aVueMer() && villa.aJardin());
        assertEquals(false, villa.aDomotique());               // optionnel non donné : valeur par défaut
    }

    @Test
    void unStudioATOujoursUnePiece() {
        Studio studio = new BienImmobilier.Builder("Studio", "Tunis", 30).nbPieces(4).construireStudio();
        assertEquals(1, studio.getNbPieces());
    }

    @Test
    void laValidationEstFaiteAvantDeLivrer() {
        assertThrows(ActionRefuseeException.class,
                () -> new BienImmobilier.Builder("Terrain", "Nabeul", 0).construireTerrain());
        assertThrows(ActionRefuseeException.class,
                () -> new BienImmobilier.Builder(" ", "Tunis", 50).construireAppartement());
        assertThrows(ActionRefuseeException.class,
                () -> new BienImmobilier.Builder("Maison", "Sfax", 120).nbPieces(0).construireMaison());
        assertThrows(ActionRefuseeException.class,
                () -> new BienImmobilier.Builder("Villa", "Sousse", 300).nbChambres(0).construireVilla());
    }
}
