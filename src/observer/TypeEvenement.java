package observer;

/** Événements diffusés par une Demande à ses observateurs (pattern Observer). */
public enum TypeEvenement {
    NOUVELLE_DEMANDE,
    DEMANDE_ACCEPTEE,
    DEMANDE_REFUSEE,
    /** Ajouté (point A.4 validé) : la fiche demande de notifier les deux parties. */
    VENTE_CONCLUE
}
