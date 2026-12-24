package factorymethod;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.ActionRefuseeException;
import model.Annonce;
import model.Client;
import model.Format;
import model.Identifiable;
import observer.EvenementDemande;
import observer.ObservateurDemande;
import observer.TypeEvenement;
import state.EnAttente;
import state.EtatDemande;
import strategy.PaymentStrategy;
import templatemethod.Contrat;

/**
 * Demande de location ou offre d'achat. Trois patterns se croisent ici :
 * - State : accepter() et refuser() sont délégués à l'état courant (EnAttente, Acceptee, Refusee).
 * - Observer : la demande est le « sujet » ; elle publie des EvenementDemande vers ses observateurs
 *   sans connaître leurs classes (abonner / desabonner / publier, comme en séance 9).
 * - Factory Method : creerContrat() est abstraite, chaque sous-classe crée son propre contrat.
 */
public abstract class Demande implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private final LocalDate dateEnvoi;
    private final Client client;
    private final Annonce annonce;
    private EtatDemande etat;
    private final List<ObservateurDemande> observateurs = new ArrayList<>();
    private boolean envoyee = false;
    private Contrat contrat;

    protected Demande(Client client, Annonce annonce) {
        if (client == null) {
            throw new ActionRefuseeException("vous devez être connecté pour envoyer une demande.");
        }
        if (annonce == null) {
            throw new ActionRefuseeException("l'annonce est obligatoire.");
        }
        annonce.recevoirDemande(this);   // RG-03 : l'état de l'annonce accepte ou refuse
        this.id = ++compteur;
        this.dateEnvoi = LocalDate.now();
        this.client = client;
        this.annonce = annonce;
        this.etat = new EnAttente();     // toute demande démarre EnAttente
    }

    // ----- State -----

    /** L'état décide (il lève une exception si l'action est interdite) ; si tout s'est bien passé, on publie. */
    public void accepter() {
        etat.accepter(this);
        publier(TypeEvenement.DEMANDE_ACCEPTEE);
    }

    public void refuser() {
        etat.refuser(this);
        publier(TypeEvenement.DEMANDE_REFUSEE);
    }

    public void setEtat(EtatDemande etat) {
        this.etat = etat;
    }

    // ----- Factory Method -----

    /** DemandeLocation crée un ContratLocation, OffreAchat crée un ContratVente (RG-07). */
    public abstract Contrat creerContrat(PaymentStrategy mode, Map<String, Double> options);

    /** Vérifications communes, appelées au début de creerContrat() par les sous-classes. */
    protected void verifierCreationContrat(PaymentStrategy mode) {
        if (!etat.permetContrat()) {
            throw new ActionRefuseeException(getDesignation() + " est " + etat.getNom()
                    + " : un contrat ne peut être créé qu'à partir d'une demande acceptée.");
        }
        if (contrat != null) {
            throw new ActionRefuseeException("un contrat existe déjà pour " + getDesignation()
                    + " (contrat n°" + contrat.getId() + ").");
        }
        if (mode == null) {
            throw new ActionRefuseeException("un mode de paiement doit être choisi.");
        }
    }

    protected void enregistrerContrat(Contrat contrat) {
        this.contrat = contrat;
    }

    // ----- Observer -----

    public void abonner(ObservateurDemande o) {
        if (o != null) {
            observateurs.add(o);
        }
    }

    /** Tout abonnement doit pouvoir se défaire (piège de l'abonné fantôme, séance 9). */
    public void desabonner(ObservateurDemande o) {
        observateurs.remove(o);
    }

    /**
     * Publie NOUVELLE_DEMANDE, une seule fois, quand les observateurs sont abonnés.
     * (Le constructeur ne peut pas le faire : à ce moment personne n'est encore abonné.)
     */
    public void envoyer() {
        if (envoyee) {
            throw new ActionRefuseeException(getDesignation() + " a déjà été envoyée.");
        }
        envoyee = true;
        publier(TypeEvenement.NOUVELLE_DEMANDE);
    }

    /** Appelée par ContratVente quand la vente est conclue ; public car ContratVente est dans
     *  le paquetage templatemethod, mais personne d'autre ne doit l'appeler. */
    public void signalerVenteConclue() {
        publier(TypeEvenement.VENTE_CONCLUE);
    }

    /** Privée : seule la demande décide quand un événement a lieu. */
    private void publier(TypeEvenement type) {
        EvenementDemande evt = new EvenementDemande(type, this);
        for (ObservateurDemande o : List.copyOf(observateurs)) {   // copie défensive : un désabonnement
            o.reagir(evt);                                         // pendant reagir() ne casse pas la boucle
        }
    }

    // ----- Affichage -----

    /** "demande" ou "offre". */
    public abstract String getLibelle();

    /** "la demande n°3" ou "l'offre n°2". */
    public abstract String getDesignation();

    public String getNomEtat() {
        return etat.getNom();
    }

    @Override
    public int getId() {
        return id;
    }

    public LocalDate getDateEnvoi() {
        return dateEnvoi;
    }

    public Client getClient() {
        return client;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public EtatDemande getEtat() {
        return etat;
    }

    public Contrat getContrat() {
        return contrat;
    }

    @Override
    public String toString() {
        return Format.majuscule(getLibelle()) + " n°" + id + " - " + annonce.getBien() + " (" + getNomEtat() + ")";
    }
}
