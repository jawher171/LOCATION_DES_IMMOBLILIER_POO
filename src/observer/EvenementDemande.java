package observer;

import factorymethod.Demande;

/**
 * Pattern Observer : l'événement publié par une Demande (son « sujet »).
 * Record : immuable et concis, comme EvenementEmprunt en séance 9.
 */
public record EvenementDemande(TypeEvenement type, Demande demande) {
}
