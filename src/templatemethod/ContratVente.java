package templatemethod;

import decorator.Tarif;
import factorymethod.OffreAchat;
import java.time.LocalDate;
import model.ActionRefuseeException;
import model.StatutPaiement;
import state.EnAttentePaiement;
import state.EtatContratVente;
import strategy.PaymentStrategy;

/**
 * Template Method : redéfinit verifierAutorisation() et apresPaiementConfirme() de Contrat.payer().
 * State : conclure() et annuler() sont délégués à l'état courant (EtatContratVente).
 * Observer : une vente conclue est signalée à la demande, qui prévient ses observateurs.
 */
public class ContratVente extends Contrat {

    private final LocalDate dateSignature;
    private EtatContratVente etat;

    public ContratVente(OffreAchat offre, PaymentStrategy strategie, Tarif tarif) {
        super(offre, strategie, tarif);
        this.dateSignature = LocalDate.now();
        this.etat = new EnAttentePaiement();
    }

    // ----- State -----

    public void conclure() {
        etat.conclure(this);                    // l'état refuse si la vente n'est pas conclusible
        getDemande().signalerVenteConclue();    // Observer : les deux parties sont prévenues
    }

    public void annuler() {
        etat.annuler(this);
    }

    public void setEtat(EtatContratVente etat) {
        this.etat = etat;
    }

    public boolean prixPaye() {
        return contientPaiement(StatutPaiement.CONFIRME);
    }

    public boolean paiementEnCours() {
        return contientPaiement(StatutPaiement.EN_ATTENTE);
    }

    // ----- Template Method : les deux étapes propres à la vente -----

    @Override
    protected void verifierAutorisation() {
        if (!etat.autoriserPaiement()) {
            throw new ActionRefuseeException("le contrat de vente n°" + getId()
                    + " n'accepte plus de paiement (état : " + etat.getNom() + ").");
        }
        // Point A.7 validé : un seul paiement, donc pas de second paiement pendant qu'un autre attend.
        if (paiementEnCours()) {
            throw new ActionRefuseeException("un paiement attend déjà la confirmation du propriétaire sur le contrat de vente n°"
                    + getId() + ".");
        }
    }

    /** RG-11 : la confirmation du paiement d'une vente conclut la vente. */
    @Override
    protected void apresPaiementConfirme() {
        conclure();
    }

    @Override
    public String getLibelle() {
        return "contrat de vente";
    }

    @Override
    public String getNomEtat() {
        return etat.getNom();
    }

    public EtatContratVente getEtat() {
        return etat;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }
}
