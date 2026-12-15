package state;

import model.Annonce;

/**
 * Pattern State (annonce). Chaque état concret décide si l'action est permise :
 * il fait la transition (a.setEtat(...)) ou lève ActionRefuseeException.
 * L'Annonce n'a donc aucun if/else sur son état.
 */
public interface EtatAnnonce {

    void recevoirDemande(Annonce a);

    void reserver(Annonce a);

    void liberer(Annonce a);

    void cloturer(Annonce a);

    void retirer(Annonce a);

    /** Nom affiché : PUBLIEE, RESERVEE, CLOTUREE, RETIREE. */
    String getNom();

    /** Seule une annonce publiée apparaît dans la recherche. */
    default boolean estPubliee() {
        return false;
    }

    /** Publiee ou Reservee : un bien n'a qu'une annonce active à la fois (RG-06). */
    default boolean estActive() {
        return false;
    }
}
