package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.ActionRefuseeException;
import model.Annonce;
import model.Client;
import model.Contrat;
import model.ContratLocation;
import model.ContratVente;
import model.Demande;
import model.DemandeLocation;
import model.Paiement;
import model.Proprietaire;
import model.StatutPaiement;
import model.TypeEvenement;
import model.Utilisateur;
import observer.NotifClient;
import observer.NotifProprietaire;
import repository.AnnonceRepository;
import repository.ContratRepository;
import repository.DemandeRepository;
import repository.PaiementRepository;
import strategy.PaymentStrategy;

/**
 * Point d'entrée des demandes, contrats et paiements.
 * Le service vérifie QUI agit (rôle, propriétaire, client du contrat) puis délègue au modèle :
 * ce sont les états (State) qui acceptent ou refusent les actions.
 */
public class TransactionService {

    private final AnnonceRepository annonces;
    private final DemandeRepository demandes;
    private final ContratRepository contrats;
    private final PaiementRepository paiements;

    public TransactionService(AnnonceRepository annonces, DemandeRepository demandes,
                              ContratRepository contrats, PaiementRepository paiements) {
        this.annonces = annonces;
        this.demandes = demandes;
        this.contrats = contrats;
        this.paiements = paiements;
    }

    // ===================== Demandes =====================

    /** RG-01 (connecté), RG-03 (annonce Publiee : c'est l'état de l'annonce qui le vérifie). */
    public Demande envoyerDemande(Utilisateur u, int idAnnonce) {
        Client client = ControleAcces.exigerClient(u);
        Annonce annonce = trouverAnnonce(idAnnonce);
        Demande demande = client.envoyerDemande(annonce);
        // Observer : on abonne les deux parties, puis la demande diffuse l'événement.
        demande.ajouterListener(new NotifProprietaire(annonce.getProprietaire()));
        demande.ajouterListener(new NotifClient(client));
        demandes.ajouter(demande);
        demande.notifierListeners(TypeEvenement.NOUVELLE_DEMANDE);
        return demande;
    }

    /** RG-04 : seul le propriétaire du bien, et seulement une demande EnAttente (vérifié par l'état). */
    public Demande traiterDemande(Utilisateur u, int idDemande, boolean accepter) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        Demande demande = trouverDemande(idDemande);
        if (accepter) {
            proprietaire.accepterDemande(demande);
        } else {
            proprietaire.refuserDemande(demande);
        }
        return demande;
    }

    public List<Demande> demandesDuClient(Utilisateur u) {
        return demandes.trouverParClient(ControleAcces.exigerClient(u).getId());
    }

    public List<Demande> demandesRecues(Utilisateur u) {
        return demandes.trouverParProprietaire(ControleAcces.exigerProprietaire(u).getId());
    }

    // ===================== Contrats =====================

    /**
     * RG-07 et RG-08. La demande choisit elle-même le type de contrat (Factory Method).
     * Pour une location, debut et fin sont obligatoires ; pour une vente ils sont ignorés.
     */
    public Contrat creerContrat(Utilisateur u, int idDemande, String mode, LocalDate debut, LocalDate fin,
                                Map<String, Double> options) {
        Client client = ControleAcces.exigerClient(u);
        Demande demande = trouverDemande(idDemande);
        if (demande.getClient() != client) {
            throw new ActionRefuseeException(demande.getDesignation() + " ne vous appartient pas.");
        }
        PaymentStrategy strategie = PaymentStrategy.depuisNom(mode);
        if (demande instanceof DemandeLocation) {
            ContratLocation.verifierDates(debut, fin);      // RG-10, vérifiée avant de créer quoi que ce soit
        }
        Contrat contrat = demande.creerContrat(strategie, options);
        if (contrat instanceof ContratLocation location) {
            location.definirDates(debut, fin);
        }
        contrats.ajouter(contrat);
        return contrat;
    }

    public ContratLocation activerContrat(Utilisateur u, int idContrat) {
        ContratLocation contrat = contratLocation(u, idContrat);
        contrat.activer();
        return contrat;
    }

    public ContratLocation expirerContrat(Utilisateur u, int idContrat) {
        ContratLocation contrat = contratLocation(u, idContrat);
        contrat.expirer();
        return contrat;
    }

    public ContratLocation resilierContrat(Utilisateur u, int idContrat) {
        ContratLocation contrat = contratLocation(u, idContrat);
        contrat.resilier();
        return contrat;
    }

    public ContratVente annulerVente(Utilisateur u, int idContrat) {
        Contrat contrat = consulterContrat(u, idContrat);
        if (!(contrat instanceof ContratVente vente)) {
            throw new ActionRefuseeException("le contrat n°" + idContrat + " n'est pas un contrat de vente.");
        }
        vente.annuler();
        return vente;
    }

    /** Contrats du client connecté, ou des biens du propriétaire connecté. */
    public List<Contrat> contratsDe(Utilisateur u) {
        ControleAcces.exigerConnecte(u);
        if (u instanceof Client) {
            return contrats.trouverParClient(u.getId());
        }
        if (u instanceof Proprietaire) {
            return contrats.trouverParProprietaire(u.getId());
        }
        throw new ActionRefuseeException("cette action est réservée aux clients et aux propriétaires.");
    }

    /** Seules les deux parties du contrat peuvent le consulter. */
    public Contrat consulterContrat(Utilisateur u, int idContrat) {
        ControleAcces.exigerConnecte(u);
        Contrat contrat = contrats.trouverParId(idContrat);
        if (contrat == null) {
            throw new ActionRefuseeException("le contrat n°" + idContrat + " n'existe pas.");
        }
        if (u != contrat.getClient() && u != contrat.getProprietaire()) {
            throw new ActionRefuseeException("le contrat n°" + idContrat + " ne vous concerne pas.");
        }
        return contrat;
    }

    // ===================== Paiements =====================

    /**
     * Le client paie la mensualité ou le prix. « mode » est facultatif : s'il est donné,
     * il doit être celui du contrat (RG-08, point A.3 validé).
     */
    public Paiement enregistrerPaiement(Utilisateur u, int idContrat, String mode) {
        Client client = ControleAcces.exigerClient(u);
        Contrat contrat = consulterContrat(client, idContrat);
        if (mode != null && !mode.isBlank()) {
            String modeDemande = PaymentStrategy.depuisNom(mode).getNomMode();
            String modeContrat = contrat.getStrategie().getNomMode();
            if (!modeDemande.equals(modeContrat)) {
                throw new ActionRefuseeException("le contrat n°" + idContrat + " se règle uniquement en mode " + modeContrat + ".");
            }
        }
        Paiement paiement = contrat.payer();     // Template Method
        paiements.ajouter(paiement);
        return paiement;
    }

    /** Le propriétaire confirme un paiement en espèces resté EN_ATTENTE. */
    public Paiement confirmerEspeces(Utilisateur u, int idPaiement) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        Paiement paiement = paiements.trouverParId(idPaiement);
        if (paiement == null) {
            throw new ActionRefuseeException("le paiement n°" + idPaiement + " n'existe pas.");
        }
        proprietaire.confirmerEspeces(paiement);
        return paiement;
    }

    /** RG-13 : historique des paiements d'un contrat. */
    public List<Paiement> historique(Utilisateur u, int idContrat) {
        return consulterContrat(u, idContrat).getHistorique();
    }

    /** Paiements en espèces que le propriétaire doit encore confirmer. */
    public List<Paiement> paiementsEnAttente(Utilisateur u) {
        Proprietaire proprietaire = ControleAcces.exigerProprietaire(u);
        List<Paiement> resultat = new ArrayList<>();
        for (Contrat c : contrats.trouverParProprietaire(proprietaire.getId())) {
            for (Paiement p : paiements.trouverParContrat(c.getId())) {
                if (p.getStatut() == StatutPaiement.EN_ATTENTE) {
                    resultat.add(p);
                }
            }
        }
        return resultat;
    }

    // ===================== Aides =====================

    private ContratLocation contratLocation(Utilisateur u, int idContrat) {
        Contrat contrat = consulterContrat(u, idContrat);
        if (contrat instanceof ContratLocation location) {
            return location;
        }
        throw new ActionRefuseeException("le contrat n°" + idContrat + " n'est pas un contrat de location.");
    }

    private Annonce trouverAnnonce(int id) {
        Annonce annonce = annonces.trouverParId(id);
        if (annonce == null) {
            throw new ActionRefuseeException("l'annonce n°" + id + " n'existe pas.");
        }
        return annonce;
    }

    private Demande trouverDemande(int id) {
        Demande demande = demandes.trouverParId(id);
        if (demande == null) {
            throw new ActionRefuseeException("la demande n°" + id + " n'existe pas.");
        }
        return demande;
    }
}
