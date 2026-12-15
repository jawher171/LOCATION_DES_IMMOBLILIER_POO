package model;

/**
 * Levée quand une action est interdite : mauvais état (pattern State),
 * mauvais rôle, mauvais mode de paiement ou règle de gestion non respectée.
 * La console et l'interface affichent toutes deux « Refusé : » + le message.
 */
public class ActionRefuseeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ActionRefuseeException(String message) {
        super(message);
    }
}
