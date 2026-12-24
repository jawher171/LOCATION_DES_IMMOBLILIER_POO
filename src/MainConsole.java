import builder.BienImmobilier;
import factorymethod.Demande;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.ActionRefuseeException;
import model.Administrateur;
import model.Annonce;
import model.Client;
import model.CriteresRecherche;
import model.Format;
import model.Paiement;
import model.Role;
import model.StatutPaiement;
import model.TypeBien;
import model.TypeOffre;
import model.Utilisateur;
import service.AdminService;
import service.AuthService;
import service.BienService;
import service.Contexte;
import service.DonneesDemo;
import service.TransactionService;
import templatemethod.Contrat;

/**
 * Point d'entrée console. Ne contient AUCUNE règle métier : il lit une commande,
 * appelle un service et affiche le résultat ou « Refusé : » + le message du métier.
 */
public class MainConsole {

    private final Contexte ctx;
    private final Scanner scanner;

    public MainConsole(Contexte ctx, Scanner scanner) {
        this.ctx = ctx;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        new MainConsole(DonneesDemo.creerContexte(), new Scanner(System.in)).executer();
    }

    public void executer() {
        System.out.println("=== Gestion immobilière : location et vente ===");
        System.out.println("Comptes de démonstration : karim@immo.tn / karim123 (propriétaire), sara@immo.tn / sara123 (cliente),");
        System.out.println("                           ali@immo.tn / ali123 (client), admin@immo.tn / admin123 (administrateur)");
        System.out.println("Tapez « aide » pour la liste des commandes, « quitter » pour sortir.");
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String ligne = scanner.nextLine().trim();
            if (ligne.isEmpty() || ligne.startsWith("#")) {
                continue;
            }
            if (ligne.equalsIgnoreCase("quitter")) {
                break;
            }
            try {
                traiter(ligne.split("\\s+"));
            } catch (ActionRefuseeException e) {
                System.out.println("Refusé : " + e.getMessage());
            } catch (IllegalArgumentException | DateTimeParseException | IndexOutOfBoundsException e) {
                System.out.println("Commande invalide : argument manquant ou mal écrit. Tapez « aide ».");
            }
        }
        System.out.println("Au revoir.");
    }

    private void traiter(String[] m) {
        switch (m[0].toLowerCase()) {
            case "aide" -> aide();
            case "connexion" -> connexion(m);
            case "deconnexion" -> {
                auth().deconnecter();
                System.out.println("Déconnecté.");
            }
            case "inscription" -> inscription(m);
            case "notifications" -> notifications();
            // ----- client -----
            case "rechercher" -> rechercher(m);
            case "demander" -> demander(m);
            case "mes-demandes" -> afficherDemandes(ts().demandesDuClient(moi()));
            case "creer-contrat" -> creerContrat(m);
            case "payer" -> payer(m);
            // ----- client ou propriétaire -----
            case "contrats" -> contrats();
            case "historique" -> historique(m);
            case "activer" -> afficherEtat(ts().activerContrat(moi(), entier(m[1])));
            case "resilier" -> afficherEtat(ts().resilierContrat(moi(), entier(m[1])));
            case "expirer" -> afficherEtat(ts().expirerContrat(moi(), entier(m[1])));
            case "annuler" -> afficherEtat(ts().annulerVente(moi(), entier(m[1])));
            // ----- propriétaire -----
            case "biens" -> biens();
            case "ajouter-bien" -> ajouterBien(m);
            case "publier-location" -> publier(m, true);
            case "publier-vente" -> publier(m, false);
            case "annonces" -> afficherAnnonces(biensService().mesAnnonces(moi()));
            case "retirer" -> {
                Annonce a = biensService().retirerAnnonce(moi(), entier(m[1]));
                System.out.println("Annonce n°" + a.getId() + " : " + a.getNomEtat());
            }
            case "demandes" -> afficherDemandes(ts().demandesRecues(moi()));
            case "accepter" -> traiterDemande(m, true);
            case "refuser" -> traiterDemande(m, false);
            case "en-attente" -> paiementsEnAttente();
            case "confirmer-especes" -> confirmerEspeces(m);
            // ----- administrateur -----
            case "utilisateurs" -> utilisateurs();
            case "suspendre" -> {
                Utilisateur u = admin().suspendre(moi(), entier(m[1]));
                System.out.println("Compte de " + u + " : " + u.getStatut());
            }
            case "reactiver" -> {
                Utilisateur u = admin().reactiver(moi(), entier(m[1]));
                System.out.println("Compte de " + u + " : " + u.getStatut());
            }
            case "toutes-annonces" -> afficherAnnonces(admin().listerAnnonces(moi()));
            case "supprimer-annonce" -> {
                Annonce a = admin().supprimerAnnonce(moi(), entier(m[1]));
                System.out.println("Annonce n°" + a.getId() + " : " + a.getNomEtat());
            }
            default -> System.out.println("Commande inconnue : " + m[0] + ". Tapez « aide ».");
        }
    }

    // ===================== Compte =====================

    private void connexion(String[] m) {
        Utilisateur u = auth().connecter(m[1], m[2]);
        System.out.println("Connecté : " + u.getPrenom() + " (" + u.getRole().getLibelle() + ")");
    }

    private void inscription(String[] m) {
        Role role = Role.valueOf(Format.normaliser(m[1]).toUpperCase());
        Utilisateur u = auth().inscrire(m[3], m[2], m[4], m[5], role);
        System.out.println("Compte n°" + u.getId() + " créé : " + u + " (" + role.getLibelle() + ")");
    }

    private void notifications() {
        Utilisateur u = moi();
        if (u == null) {
            System.out.println("Refusé : vous devez être connecté.");
            return;
        }
        if (u.getNotifications().isEmpty()) {
            System.out.println("Aucune notification.");
        }
        for (String n : u.getNotifications()) {
            System.out.println("  - " + n);
        }
    }

    // ===================== Client =====================

    /** rechercher <location|vente|tout> [ville] [prixMin] [prixMax] [type] ; « * » = indifférent. */
    private void rechercher(String[] m) {
        String offre = argument(m, 1);
        TypeOffre typeOffre = offre == null || offre.equalsIgnoreCase("tout") ? null : TypeOffre.valueOf(offre.toUpperCase());
        String type = argument(m, 5);
        CriteresRecherche criteres = new CriteresRecherche(typeOffre, argument(m, 2), nombre(argument(m, 3)),
                nombre(argument(m, 4)), type == null ? null : TypeBien.depuisTexte(type));
        List<Annonce> annonces = ctx.getRechercheService().rechercher(criteres);
        if (annonces.isEmpty()) {
            System.out.println("Aucune annonce publiée ne correspond.");
        }
        for (Annonce a : annonces) {
            System.out.println("[" + a.getId() + "] " + a);
        }
    }

    private void demander(String[] m) {
        Demande d = ts().envoyerDemande(moi(), entier(m[1]));
        String type = d.getAnnonce().getTypeOffre() == TypeOffre.VENTE ? "Offre d'achat" : "Demande de location";
        System.out.println(type + " n°" + d.getId() + " créée : " + d.getNomEtat());
    }

    /**
     * Vente    : creer-contrat <demande> <mode>
     * Location : creer-contrat <demande> <debut AAAA-MM-JJ> <fin> <mode> [charges:50] [parking:30] [assurance:20]
     */
    private void creerContrat(String[] m) {
        int idDemande = entier(m[1]);
        boolean location = m.length >= 5 && m[2].matches("\\d{4}-\\d{2}-\\d{2}");
        LocalDate debut = location ? LocalDate.parse(m[2]) : null;
        LocalDate fin = location ? LocalDate.parse(m[3]) : null;
        String mode = location ? m[4] : m[2];
        Map<String, Double> options = new LinkedHashMap<>();
        for (int i = location ? 5 : 3; i < m.length; i++) {
            String[] option = m[i].split(":");
            options.put(option[0], Double.parseDouble(option[1]));
        }
        Contrat c = ts().creerContrat(moi(), idDemande, mode, debut, fin, options);
        String mode2 = c.getStrategie().getNomMode();
        if (location) {
            System.out.println("Contrat de location n°" + c.getId() + " créé : " + c.getNomEtat() + ", mode : " + mode2);
            System.out.println("  " + c.getTarif().getDescription() + " = " + Format.montant(c.getMontant()) + " DT par mois");
        } else {
            System.out.println("Contrat de vente n°" + c.getId() + " créé : " + c.getNomEtat() + ", "
                    + Format.montant(c.getMontant()) + " DT, mode : " + mode2);
        }
    }

    /** payer <contrat> [mode] */
    private void payer(String[] m) {
        int idContrat = entier(m[1]);
        String etatAvant = ts().consulterContrat(moi(), idContrat).getNomEtat();
        Paiement p = ts().enregistrerPaiement(moi(), idContrat, argument(m, 2));
        System.out.println(p + (p.getStatut() == StatutPaiement.EN_ATTENTE ? " (à confirmer par le propriétaire)" : ""));
        if (!p.getContrat().getNomEtat().equals(etatAvant)) {
            afficherEtat(p.getContrat());
        }
    }

    // ===================== Contrats =====================

    private void contrats() {
        List<Contrat> contrats = ts().contratsDe(moi());
        if (contrats.isEmpty()) {
            System.out.println("Aucun contrat.");
        }
        for (Contrat c : contrats) {
            System.out.println("[" + c.getId() + "] " + c);
        }
    }

    private void historique(String[] m) {
        List<Paiement> paiements = ts().historique(moi(), entier(m[1]));
        if (paiements.isEmpty()) {
            System.out.println("Aucun paiement.");
        }
        for (Paiement p : paiements) {
            System.out.println("  " + p + " - " + p.getDate() + " - réf. " + p.getReference());
        }
    }

    private void afficherEtat(Contrat c) {
        System.out.println("Contrat n°" + c.getId() + " : " + c.getNomEtat()
                + " (annonce n°" + c.getAnnonce().getId() + " : " + c.getAnnonce().getNomEtat() + ")");
    }

    // ===================== Propriétaire =====================

    private void biens() {
        for (BienImmobilier b : biensService().mesBiens(moi())) {
            System.out.println("[" + b.getId() + "] " + b.getType() + " - " + b + " - " + Format.montant(b.getSurface())
                    + " m² - " + b.getCaracteristiques() + " (louable : " + (b.estLouable() ? "oui" : "non") + ")");
        }
    }

    /** ajouter-bien <type> cle=valeur ... (le « _ » remplace l'espace dans les valeurs) */
    private void ajouterBien(String[] m) {
        Map<String, String> donnees = new LinkedHashMap<>();
        for (int i = 2; i < m.length; i++) {
            String[] couple = m[i].split("=", 2);
            donnees.put(couple[0], couple[1].replace('_', ' '));
        }
        BienImmobilier b = biensService().ajouterBien(moi(), TypeBien.depuisTexte(m[1]), donnees);
        System.out.println("Bien n°" + b.getId() + " ajouté : " + b.getType() + " - " + b);
    }

    private void publier(String[] m, boolean location) {
        int idBien = entier(m[1]);
        double montant = Double.parseDouble(m[2]);
        Annonce a = location ? biensService().publierLocation(moi(), idBien, montant)
                : biensService().publierVente(moi(), idBien, montant);
        System.out.println("Annonce n°" + a.getId() + " publiée : " + a);
    }

    private void traiterDemande(String[] m, boolean accepter) {
        Demande d = ts().traiterDemande(moi(), entier(m[1]), accepter);
        System.out.println(Format.majuscule(d.getLibelle()) + " n°" + d.getId() + " : " + d.getNomEtat()
                + " (annonce n°" + d.getAnnonce().getId() + " : " + d.getAnnonce().getNomEtat() + ")");
    }

    private void paiementsEnAttente() {
        List<Paiement> paiements = ts().paiementsEnAttente(moi());
        if (paiements.isEmpty()) {
            System.out.println("Aucun paiement en attente.");
        }
        for (Paiement p : paiements) {
            System.out.println("  " + p + " - contrat n°" + p.getContrat().getId());
        }
    }

    private void confirmerEspeces(String[] m) {
        Paiement p = ts().confirmerEspeces(moi(), entier(m[1]));
        System.out.println(p);
        afficherEtat(p.getContrat());
    }

    // ===================== Administrateur =====================

    private void utilisateurs() {
        for (Utilisateur u : admin().listerUtilisateurs(moi())) {
            System.out.println("[" + u.getId() + "] " + u + " - " + u.getEmail() + " - " + u.getRole().getLibelle()
                    + " - " + u.getStatut());
        }
    }

    // ===================== Affichage commun =====================

    private void afficherAnnonces(List<Annonce> annonces) {
        if (annonces.isEmpty()) {
            System.out.println("Aucune annonce.");
        }
        for (Annonce a : annonces) {
            System.out.println("[" + a.getId() + "] " + a.getTypeOffre().getLibelle() + " - " + a);
        }
    }

    private void afficherDemandes(List<Demande> demandes) {
        if (demandes.isEmpty()) {
            System.out.println("Aucune demande.");
        }
        for (Demande d : demandes) {
            String contrat = d.getContrat() == null ? "" : " - contrat n°" + d.getContrat().getId();
            System.out.println("[" + d.getId() + "] " + d + " - client : " + d.getClient() + contrat);
        }
    }

    private void aide() {
        System.out.println("""
                Compte        : connexion <email> <mdp> | deconnexion | notifications
                                inscription <client|proprietaire> <prenom> <nom> <email> <mdp>
                Client        : rechercher <location|vente|tout> [ville] [prixMin] [prixMax] [type]   (* = indifférent)
                                demander <annonce> | mes-demandes
                                creer-contrat <demande> <mode>                                   (vente)
                                creer-contrat <demande> <debut> <fin> <mode> [charges:50] [parking:30] [assurance:20]
                                payer <contrat> [mode]
                Contrats      : contrats | historique <contrat> | activer <c> | resilier <c> | expirer <c> | annuler <c>
                Propriétaire  : biens | ajouter-bien <type> titre=... ville=... surface=... [cle=valeur...]
                                publier-location <bien> <loyer> | publier-vente <bien> <prix> | annonces | retirer <annonce>
                                demandes | accepter <demande> | refuser <demande> | en-attente | confirmer-especes <paiement>
                Administrateur: utilisateurs | suspendre <id> | reactiver <id> | toutes-annonces | supprimer-annonce <id>
                Modes : bancaire, especes, cryptomonnaie.   Types : appartement, studio, maison, villa,
                        villa_haut_standing, terrain, local_commercial.""");
    }

    // ===================== Petites aides =====================

    private Utilisateur moi() {
        return auth().getUtilisateurCourant();
    }

    private AuthService auth() {
        return ctx.getAuthService();
    }

    private TransactionService ts() {
        return ctx.getTransactionService();
    }

    private BienService biensService() {
        return ctx.getBienService();
    }

    private AdminService admin() {
        return ctx.getAdminService();
    }

    private static String argument(String[] m, int i) {
        return i < m.length && !m[i].equals("*") ? m[i] : null;
    }

    private static Double nombre(String texte) {
        return texte == null ? null : Double.valueOf(texte);
    }

    private static int entier(String texte) {
        return Integer.parseInt(texte);
    }
}
