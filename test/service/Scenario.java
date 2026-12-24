package service;

import builder.BienImmobilier;
import factorymethod.Demande;
import java.time.LocalDate;
import java.util.Map;
import model.Annonce;
import model.AnnonceLocation;
import model.AnnonceVente;
import model.Role;
import model.TypeBien;
import model.Utilisateur;
import templatemethod.ContratLocation;
import templatemethod.ContratVente;

/**
 * Jeu de données minimal, recréé pour CHAQUE test (aucun état partagé entre tests).
 * Ce n'est pas un test : c'est une aide utilisée par les classes de test.
 */
public class Scenario {

    public final Contexte ctx = new Contexte();
    public final Utilisateur admin;
    public final Utilisateur karim;
    public final Utilisateur mounir;
    public final Utilisateur sara;
    public final Utilisateur ali;
    public final BienImmobilier appartement;
    public final BienImmobilier terrain;
    public final BienImmobilier villaHautStanding;

    public Scenario() {
        AuthService auth = ctx.getAuthService();
        admin = auth.inscrire("Admin", "Admin", "admin@test.tn", "admin123", Role.ADMINISTRATEUR);
        karim = auth.inscrire("Ben Salah", "Karim", "karim@test.tn", "karim123", Role.PROPRIETAIRE);
        mounir = auth.inscrire("Jaziri", "Mounir", "mounir@test.tn", "mounir123", Role.PROPRIETAIRE);
        sara = auth.inscrire("Trabelsi", "Sara", "sara@test.tn", "sara123", Role.CLIENT);
        ali = auth.inscrire("Gharbi", "Ali", "ali@test.tn", "ali123", Role.CLIENT);

        BienService biens = ctx.getBienService();
        appartement = biens.ajouterBien(karim, TypeBien.APPARTEMENT, DonneesDemo.donnees(
                "titre", "Appartement S+2", "ville", "Sousse", "surface", "95", "nbPieces", "3", "etage", "2"));
        terrain = biens.ajouterBien(karim, TypeBien.TERRAIN, DonneesDemo.donnees(
                "titre", "Terrain", "ville", "Nabeul", "surface", "500", "constructible", "oui"));
        villaHautStanding = biens.ajouterBien(karim, TypeBien.VILLA_HAUT_STANDING, DonneesDemo.donnees(
                "titre", "Villa haut standing", "ville", "Hammamet", "surface", "420", "piscine", "oui"));
    }

    public TransactionService ts() {
        return ctx.getTransactionService();
    }

    public AnnonceLocation louerAppartement(double loyer) {
        return ctx.getBienService().publierLocation(karim, appartement.getId(), loyer);
    }

    public AnnonceVente vendreVilla(double prix) {
        return ctx.getBienService().publierVente(karim, villaHautStanding.getId(), prix);
    }

    /** Sara envoie une demande et Karim l'accepte. */
    public Demande demandeAcceptee(Annonce annonce) {
        Demande d = ts().envoyerDemande(sara, annonce.getId());
        ts().traiterDemande(karim, d.getId(), true);
        return d;
    }

    public ContratLocation contratLocation(String mode, Map<String, Double> options) {
        Demande d = demandeAcceptee(louerAppartement(800));
        return (ContratLocation) ts().creerContrat(sara, d.getId(), mode,
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 11, 30), options);
    }

    public ContratLocation contratLocationActif(String mode) {
        ContratLocation c = contratLocation(mode, Map.of());
        ts().activerContrat(sara, c.getId());
        return c;
    }

    public ContratVente contratVente(String mode) {
        Demande d = demandeAcceptee(vendreVilla(350000));
        return (ContratVente) ts().creerContrat(sara, d.getId(), mode, null, null, Map.of());
    }
}
