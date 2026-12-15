package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import observer.DemandeListener;
import state.EnAttente;
import state.EtatDemande;
import strategy.PaymentStrategy;

/**
 * Demande de location ou offre d'achat.
 * - State : accepter() et refuser() sont délégués à l'état courant (EnAttente, Acceptee, Refusee).
 * - Observer : la demande est le « sujet » ; elle prévient ses DemandeListener sans les connaître en détail.
 * - Factory Method : creerContrat() est abstraite, chaque sous-classe crée son propre contrat.
 */
public abstract class Demande implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private final LocalDate dateEnvoi;
    private final Client client;
    private final Annonce annonce;
    private EtatDemande etat;
    private final List<DemandeListener> listeners = new ArrayList<>();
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

    public void accepter() {
        etat.accepter(this);
    }

    public void refuser() {
        etat.refuser(this);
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

    public void ajouterListener(DemandeListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void notifierListeners(TypeEvenement evenement) {
        for (DemandeListener listener : listeners) {
            listener.actualiser(this, evenement);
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
