package observer;

/**
 * Pattern Observer : un observateur d'une Demande.
 * La Demande ne connaît que cette interface : ajouter une réaction (notification,
 * statistiques...) = un abonné de plus, zéro modification de la Demande (OCP).
 * Interface fonctionnelle : un observateur peut aussi s'écrire en lambda.
 */
@FunctionalInterface
public interface ObservateurDemande {

    void reagir(EvenementDemande evt);
}
