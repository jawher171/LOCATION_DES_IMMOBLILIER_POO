package repository;

import java.util.List;

/**
 * Pattern Repository : isole la lecture et l'écriture des données.
 * Les services ne connaissent que ces interfaces ; les versions en mémoire
 * pourront être remplacées par un fichier ou une base sans toucher aux services.
 */
public interface Repository<T> {

    void ajouter(T t);

    /** Renvoie null si l'identifiant est inconnu. */
    T trouverParId(int id);

    List<T> trouverTous();

    void supprimer(int id);
}
