package model;

import builder.BienImmobilier;
import factorymethod.Demande;
import java.time.LocalDate;
import state.EtatAnnonce;
import state.Publiee;

/**
 * L'annonce porte le prix, le type d'offre et un état (pattern State).
 * Elle remplace l'ancien booléen « disponible ».
 * Contexte du State : chaque action est déléguée à l'état courant, qui l'accepte ou la refuse.
 */
public abstract class Annonce implements Identifiable {

    private static int compteur = 0;

    private final int id;
    private final LocalDate datePublication;
    private final BienImmobilier bien;
    private EtatAnnonce etat;

    /** Les sous-classes vérifient le bien et le prix AVANT d'appeler ce constructeur. */
    protected Annonce(BienImmobilier bien) {
        this.id = ++compteur;
        this.datePublication = LocalDate.now();
        this.bien = bien;
        this.etat = new Publiee();
    }

    public abstract double getPrix();

    public abstract TypeOffre getTypeOffre();

    /** Factory Method : une annonce de location crée une DemandeLocation, une annonce de vente une OffreAchat. */
    public abstract Demande creerDemande(Client client);

    // ----- Actions déléguées à l'état courant (pattern State) -----

    /** RG-03 : seule une annonce Publiee accepte une demande. */
    public void recevoirDemande(Demande demande) {
        etat.recevoirDemande(this);
    }

    public void reserver() {
        etat.reserver(this);
    }

    public void liberer() {
        etat.liberer(this);
    }

    public void cloturer() {
        etat.cloturer(this);
    }

    public void retirer() {
        etat.retirer(this);
    }

    /** Appelée par les états concrets pour passer à l'état suivant. */
    public void setEtat(EtatAnnonce etat) {
        this.etat = etat;
    }

    public EtatAnnonce getEtat() {
        return etat;
    }

    public String getNomEtat() {
        return etat.getNom();
    }

    public boolean estPubliee() {
        return etat.estPubliee();
    }

    public boolean estActive() {
        return etat.estActive();
    }

    @Override
    public int getId() {
        return id;
    }

    public LocalDate getDatePublication() {
        return datePublication;
    }

    public BienImmobilier getBien() {
        return bien;
    }

    public Proprietaire getProprietaire() {
        return bien.getProprietaire();
    }

    @Override
    public String toString() {
        return bien.getTitre() + " - " + bien.getVille() + " - " + Format.montant(getPrix()) + " DT - " + getNomEtat();
    }
}
