package templatemethod;

import builder.BienImmobilier;
import decorator.Tarif;
import factorymethod.Demande;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.ActionRefuseeException;
import model.Annonce;
import model.Client;
import model.Format;
import model.Identifiable;
import model.Paiement;
import model.Proprietaire;
import model.StatutPaiement;
import strategy.PaymentStrategy;

/**
 * Pattern Template Method : payer() fixe les étapes d'un paiement, dans le même ordre pour tous les contrats.
 * Les sous-classes ne font varier que deux étapes :
 *   - verifierAutorisation() : abstraite, chaque contrat consulte son propre état ;
 *   - apresPaiementConfirme() : vide par défaut (location), la vente y déclenche conclure().
 * Le contrat garde aussi UNE stratégie de paiement (Strategy, RG-08) et un Tarif (Decorator).
 */
public abstract class Contrat implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private final Demande demande;
    /** final : la stratégie est fixée à la création et ne change plus (RG-08). */
    private final PaymentStrategy strategie;
    private final Tarif tarif;
    private final List<Paiement> paiements = new ArrayList<>();

    protected Contrat(Demande demande, PaymentStrategy strategie, Tarif tarif) {
        if (demande == null || strategie == null || tarif == null) {
            throw new ActionRefuseeException("un contrat exige une demande, un mode de paiement et un tarif.");
        }
        this.id = ++compteur;
        this.demande = demande;
        this.strategie = strategie;
        this.tarif = tarif;
    }

    /** MÉTHODE MODÈLE : final, aucune sous-classe ne peut changer l'ordre des étapes. */
    public final Paiement payer() {
        verifierAutorisation();                               // 1. l'état du contrat autorise-t-il un paiement ?
        double montant = tarif.getMontant();                  // 2. montant calculé par le Decorator
        Paiement paiement = strategie.payer(this, montant);   // 3. délégation à la Strategy
        paiements.add(paiement);                              // 4. enregistrement dans l'historique (RG-13)
        if (strategie.valider(paiement)) {                    // 5. validation selon le mode (RG-11)
            confirmerPaiement(paiement);                      // 6. confirmation, puis apresPaiementConfirme()
        }
        return paiement;
    }

    /** Appelée par payer() si le mode valide tout de suite, ou plus tard par le propriétaire (espèces). */
    public void confirmerPaiement(Paiement paiement) {
        if (paiement == null || !paiements.contains(paiement)) {
            throw new ActionRefuseeException("ce paiement n'appartient pas au contrat n°" + id + ".");
        }
        paiement.confirmer();
        apresPaiementConfirme();
    }

    /** Étape variable n°1 : refuse le paiement si l'état du contrat ne l'autorise pas (RG-09). */
    protected abstract void verifierAutorisation();

    /** Étape variable n°2 : ne fait rien par défaut (une mensualité ne change pas l'état d'une location). */
    protected void apresPaiementConfirme() {
    }

    public boolean contientPaiement(StatutPaiement statut) {
        for (Paiement p : paiements) {
            if (p.getStatut() == statut) {
                return true;
            }
        }
        return false;
    }

    public List<Paiement> getHistorique() {
        return Collections.unmodifiableList(new ArrayList<>(paiements));
    }

    /** "contrat de location" ou "contrat de vente". */
    public abstract String getLibelle();

    public abstract String getNomEtat();

    @Override
    public int getId() {
        return id;
    }

    public Demande getDemande() {
        return demande;
    }

    public PaymentStrategy getStrategie() {
        return strategie;
    }

    public Tarif getTarif() {
        return tarif;
    }

    public double getMontant() {
        return tarif.getMontant();
    }

    public Client getClient() {
        return demande.getClient();
    }

    public Annonce getAnnonce() {
        return demande.getAnnonce();
    }

    public BienImmobilier getBien() {
        return demande.getAnnonce().getBien();
    }

    public Proprietaire getProprietaire() {
        return getBien().getProprietaire();
    }

    @Override
    public String toString() {
        return Format.majuscule(getLibelle()) + " n°" + id + " - " + getBien() + " - " + Format.montant(getMontant())
                + " DT - mode : " + strategie.getNomMode() + " - " + getNomEtat();
    }
}
