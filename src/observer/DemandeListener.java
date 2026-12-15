package observer;

import model.Demande;
import model.TypeEvenement;

/**
 * Pattern Observer : un observateur d'une Demande.
 * La Demande appelle actualiser() sans savoir ce que fait chaque observateur.
 */
public interface DemandeListener {

    void actualiser(Demande demande, TypeEvenement evenement);
}
