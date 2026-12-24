package decorator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import model.ActionRefuseeException;
import org.junit.jupiter.api.Test;

class TarifTest {

    @Test
    void loyerAvecChargesEtParkingDonne880() {
        Tarif tarif = new Parking(new Charges(new TarifBase(800, "Loyer"), 50), 30);
        assertEquals(880, tarif.getMontant(), 0.001);
        assertEquals("Loyer 800 DT + charges 50 DT + parking 30 DT", tarif.getDescription());
    }

    @Test
    void lOrdreDesOptionsNeChangePasLeTotal() {
        Tarif a = new Assurance(new Parking(new Charges(new TarifBase(800, "Loyer"), 50), 30), 20);
        Tarif b = new Charges(new Assurance(new Parking(new TarifBase(800, "Loyer"), 30), 20), 50);
        assertEquals(a.getMontant(), b.getMontant(), 0.001);
        assertEquals(900, a.getMontant(), 0.001);
    }

    @Test
    void ajouterOptionParSonNom() {
        Tarif tarif = OptionTarif.ajouterOption(new TarifBase(800, "Loyer"), "charges", 50);
        assertEquals(850, tarif.getMontant(), 0.001);
        assertThrows(ActionRefuseeException.class, () -> OptionTarif.ajouterOption(tarif, "piscine", 10));
    }

    @Test
    void montantsStrictementPositifs() {
        assertThrows(ActionRefuseeException.class, () -> new TarifBase(0, "Loyer"));
        assertThrows(ActionRefuseeException.class, () -> new Charges(new TarifBase(800, "Loyer"), -5));
    }
}
