package model;

import java.time.LocalDate;
import templatemethod.Contrat;

/** Un paiement simulé. Son statut est une simple énumération (fiche 4.1). */
public class Paiement implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private final Contrat contrat;
    private final double montant;
    private final LocalDate date;
    private StatutPaiement statut;
    private final String reference;
    private final String infosSpecifiques;

    public Paiement(Contrat contrat, double montant, String reference, String infosSpecifiques) {
        if (contrat == null) {
            throw new ActionRefuseeException("un paiement est toujours rattaché à un contrat.");
        }
        if (montant <= 0) {
            throw new ActionRefuseeException("le montant d'un paiement doit être strictement positif.");
        }
        this.id = ++compteur;
        this.contrat = contrat;
        this.montant = montant;
        this.date = LocalDate.now();
        this.statut = StatutPaiement.EN_ATTENTE;
        this.reference = reference;
        this.infosSpecifiques = infosSpecifiques;
    }

    /** public car Contrat est dans le paquetage templatemethod ; on ne confirme qu'en passant par Contrat.confirmerPaiement(). */
    public void confirmer() {
        verifierEnAttente();
        statut = StatutPaiement.CONFIRME;
    }

    /** Publique : une stratégie (ex. BankPayment) peut déclarer l'échec. */
    public void echouer() {
        verifierEnAttente();
        statut = StatutPaiement.ECHOUE;
    }

    private void verifierEnAttente() {
        if (statut != StatutPaiement.EN_ATTENTE) {
            throw new ActionRefuseeException("le paiement n°" + id + " est déjà " + statut + ".");
        }
    }

    /** Un seul mode par contrat : le mode du paiement est celui du contrat. */
    public String getMode() {
        return contrat.getStrategie().getNomMode();
    }

    @Override
    public int getId() {
        return id;
    }

    public Contrat getContrat() {
        return contrat;
    }

    public double getMontant() {
        return montant;
    }

    public LocalDate getDate() {
        return date;
    }

    public StatutPaiement getStatut() {
        return statut;
    }

    public String getReference() {
        return reference;
    }

    public String getInfosSpecifiques() {
        return infosSpecifiques;
    }

    @Override
    public String toString() {
        return "Paiement n°" + id + " : " + Format.montant(montant) + " DT, " + getMode() + ", " + statut;
    }
}
