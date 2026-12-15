package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import model.Identifiable;

/** Implémentation commune en mémoire : une Map identifiant -> objet. */
public abstract class RepositoryMemoire<T extends Identifiable> implements Repository<T> {

    private final Map<Integer, T> elements = new LinkedHashMap<>();

    @Override
    public void ajouter(T t) {
        if (t == null) {
            throw new IllegalArgumentException("impossible d'enregistrer null");
        }
        elements.put(t.getId(), t);
    }

    @Override
    public T trouverParId(int id) {
        return elements.get(id);
    }

    @Override
    public List<T> trouverTous() {
        return new ArrayList<>(elements.values());
    }

    @Override
    public void supprimer(int id) {
        elements.remove(id);
    }

    /** Aide pour les recherches propres à chaque repository. */
    protected List<T> filtrer(Predicate<T> condition) {
        List<T> resultat = new ArrayList<>();
        for (T t : elements.values()) {
            if (condition.test(t)) {
                resultat.add(t);
            }
        }
        return resultat;
    }
}
