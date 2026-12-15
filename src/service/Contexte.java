package service;

import repository.AnnonceRepository;
import repository.AnnonceRepositoryMemoire;
import repository.BienRepository;
import repository.BienRepositoryMemoire;
import repository.ContratRepository;
import repository.ContratRepositoryMemoire;
import repository.DemandeRepository;
import repository.DemandeRepositoryMemoire;
import repository.PaiementRepository;
import repository.PaiementRepositoryMemoire;
import repository.UtilisateurRepository;
import repository.UtilisateurRepositoryMemoire;

/**
 * Crée UNE fois les repositories en mémoire et les services, puis les partage.
 * C'est le seul endroit qui connaît les classes « ...Memoire » : pour passer à une base
 * de données, on ne changerait que ces lignes (intérêt du Repository).
 * Pas de Singleton : MainConsole, MainGui et chaque test créent leur propre Contexte.
 */
public class Contexte {

    private final UtilisateurRepository utilisateurs = new UtilisateurRepositoryMemoire();
    private final BienRepository biens = new BienRepositoryMemoire();
    private final AnnonceRepository annonces = new AnnonceRepositoryMemoire();
    private final DemandeRepository demandes = new DemandeRepositoryMemoire();
    private final ContratRepository contrats = new ContratRepositoryMemoire();
    private final PaiementRepository paiements = new PaiementRepositoryMemoire();

    private final AuthService authService = new AuthService(utilisateurs);
    private final RechercheService rechercheService = new RechercheService(annonces);
    private final BienService bienService = new BienService(biens, annonces, contrats);
    private final TransactionService transactionService = new TransactionService(annonces, demandes, contrats, paiements);
    private final AdminService adminService = new AdminService(utilisateurs, annonces);

    public AuthService getAuthService() {
        return authService;
    }

    public RechercheService getRechercheService() {
        return rechercheService;
    }

    public BienService getBienService() {
        return bienService;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    public AdminService getAdminService() {
        return adminService;
    }
}
