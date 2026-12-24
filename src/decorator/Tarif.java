package decorator;

/**
 * Pattern Decorator : composant commun. Un TarifBase (loyer ou prix) peut être
 * enveloppé par des options ; chaque couche ajoute son montant et sa description.
 */
public interface Tarif {

    double getMontant();

    String getDescription();
}
