package staticfactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import builder.Appartement;
import builder.BienImmobilier;
import builder.LocalCommercial;
import builder.Logement;
import builder.Maison;
import builder.Studio;
import builder.Terrain;
import builder.Villa;
import builder.VillaHautStanding;
import java.util.Map;
import model.ActionRefuseeException;
import model.TypeBien;
import org.junit.jupiter.api.Test;

class BienFactoryTest {

    private static final Map<String, String> DONNEES = Map.of("titre", "Bien", "ville", "Tunis", "surface", "50");

    @Test
    void renvoieLeBonTypeParmiLesSept() {
        Map<TypeBien, Class<?>> attendus = Map.of(
                TypeBien.APPARTEMENT, Appartement.class,
                TypeBien.STUDIO, Studio.class,
                TypeBien.MAISON, Maison.class,
                TypeBien.VILLA, Villa.class,
                TypeBien.VILLA_HAUT_STANDING, VillaHautStanding.class,
                TypeBien.TERRAIN, Terrain.class,
                TypeBien.LOCAL_COMMERCIAL, LocalCommercial.class);
        for (Map.Entry<TypeBien, Class<?>> attendu : attendus.entrySet()) {
            BienImmobilier bien = BienFactory.creerBien(attendu.getKey(), DONNEES);
            assertEquals(attendu.getValue(), bien.getClass());
            assertEquals(attendu.getKey(), bien.getType());
        }
    }

    @Test
    void rejetteUnTypeInconnu() {
        assertThrows(ActionRefuseeException.class, () -> BienFactory.creerBien(null, DONNEES));
        assertThrows(ActionRefuseeException.class, () -> TypeBien.depuisTexte("chateau"));
    }

    @Test
    void heritageSurPlusieursNiveaux() {
        BienImmobilier vhs = BienFactory.creerBien(TypeBien.VILLA_HAUT_STANDING, DONNEES);
        assertInstanceOf(Villa.class, vhs);
        assertInstanceOf(Maison.class, vhs);
        assertInstanceOf(Logement.class, vhs);
        assertTrue(vhs.estDuType(TypeBien.VILLA));
        assertFalse(vhs.estDuType(TypeBien.APPARTEMENT));
    }

    @Test
    void unTerrainNEstPasLouableMaisVendable() {
        BienImmobilier terrain = BienFactory.creerBien(TypeBien.TERRAIN, DONNEES);
        assertFalse(terrain.estLouable());
        assertTrue(terrain.estVendable());
    }

    @Test
    void surfaceObligatoireEtNumerique() {
        assertThrows(ActionRefuseeException.class,
                () -> BienFactory.creerBien(TypeBien.STUDIO, Map.of("titre", "Studio", "ville", "Tunis")));
        assertThrows(ActionRefuseeException.class,
                () -> BienFactory.creerBien(TypeBien.STUDIO, Map.of("titre", "Studio", "ville", "Tunis", "surface", "abc")));
    }
}
