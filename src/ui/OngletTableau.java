package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import model.Utilisateur;
import service.Contexte;

/** Base des onglets « un tableau + des boutons d'action sur la ligne sélectionnée ». */
public abstract class OngletTableau<T> extends JPanel implements Onglet {

    private static final long serialVersionUID = 1L;

    protected final PanneauEspace espace;
    protected final transient Contexte ctx;
    protected final transient Utilisateur utilisateur;
    protected final transient TableauObjets<T> tableau;
    protected final JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));

    protected OngletTableau(PanneauEspace espace, Contexte ctx, Utilisateur utilisateur, String... colonnes) {
        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        this.espace = espace;
        this.ctx = ctx;
        this.utilisateur = utilisateur;
        this.tableau = new TableauObjets<>(colonnes);
        add(tableau.enDefilement(), BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);
    }

    /** Bouton qui appelle un service sur la ligne sélectionnée ; le métier peut refuser. */
    protected void ajouterAction(String libelle, Consumer<T> action) {
        JButton bouton = new JButton(libelle);
        bouton.addActionListener(e -> {
            T selection = tableau.getSelection();
            if (Dialogues.selectionRequise(this, selection)) {
                Dialogues.executer(this, () -> action.accept(selection));
                espace.rafraichirTout();
            }
        });
        boutons.add(bouton);
    }

    /** Bouton qui n'a pas besoin de sélection. */
    protected void ajouterBouton(String libelle, Runnable action) {
        JButton bouton = new JButton(libelle);
        bouton.addActionListener(e -> {
            Dialogues.executer(this, action);
            espace.rafraichirTout();
        });
        boutons.add(bouton);
    }
}
