package templatemethod;

import decorator.Tarif;
import factorymethod.DemandeLocation;
import java.time.LocalDate;
import model.ActionRefuseeException;
import state.EnPreparation;
import state.EtatContratLocation;
import strategy.PaymentStrategy;

/**
 * Template Method : redéfinit l'étape verifierAutorisation() de Contrat.payer().
 * State : activer(), expirer() et resilier() sont délégués à l'état courant (EtatContratLocation).
 */
public class ContratLocation extends Contrat {

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private EtatContratLocation etat;

    public ContratLocation(DemandeLocation demande, PaymentStrategy strategie, Tarif tarif) {
        super(demande, strategie, tarif);
        this.etat = new EnPreparation();
    }

    /** RG-10 : la date de fin suit la date de début. */
    public static void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new ActionRefuseeException("les dates de début et de fin sont obligatoires pour une location.");
        }
        if (!fin.isAfter(debut)) {
            throw new ActionRefuseeException("la date de fin (" + fin + ") doit suivre la date de début (" + debut + ").");
        }
    }

    /** Dates saisies pendant la préparation du contrat. */
    public void definirDates(LocalDate debut, LocalDate fin) {
        verifierDates(debut, fin);
        this.dateDebut = debut;
        this.dateFin = fin;
    }

    public boolean datesValides() {
        return dateDebut != null && dateFin != null && dateFin.isAfter(dateDebut);
    }

    // ----- State -----

    public void activer() {
        etat.activer(this);
    }

    public void expirer() {
        etat.expirer(this);
    }

    public void resilier() {
        etat.resilier(this);
    }

    public void setEtat(EtatContratLocation etat) {
        this.etat = etat;
    }

    /** Seul l'état Actif autorise les paiements : c'est donc lui qui dit si le contrat est actif (RG-06). */
    public boolean estActif() {
        return etat.autoriserPaiement();
    }

    // ----- Template Method : étape propre à la location -----

    @Override
    protected void verifierAutorisation() {
        if (!etat.autoriserPaiement()) {
            throw new ActionRefuseeException("le contrat n°" + getId() + " n'est pas actif (état : " + etat.getNom() + ").");
        }
    }

    @Override
    public String getLibelle() {
        return "contrat de location";
    }

    @Override
    public String getNomEtat() {
        return etat.getNom();
    }

    public EtatContratLocation getEtat() {
        return etat;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }
}
