package ui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.Annonce;
import model.Utilisateur;
import service.Contexte;

/**
 * Propriétaire : mes biens, ajout (fabrique), publication en location ou en vente.
 * Branchements : BienService.mesBiens, ajouterBien (via DialogueAjoutBien),
 * publierLocation / publierVente (RG-02, RG-05, RG-06, RG-10), supprimerBien.
 */
public class OngletMesBiens extends OngletTableau<builder.BienImmobilier> {

    private static final long serialVersionUID = 1L;

    public OngletMesBiens(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Type", "Titre", "Ville", "Surface (m²)", "Caractéristiques", "Louable", "Vendable");

        ajouterBouton("Ajouter un bien…", () ->
                new DialogueAjoutBien(SwingUtilities.getWindowAncestor(this), ctx, utilisateur).setVisible(true));
        ajouterAction("Publier en location…", bien -> {
            Double loyer = demanderMontant("Loyer mensuel (DT) pour « " + bien.getTitre() + " » :");
            if (loyer != null) {
                Annonce a = ctx.getBienService().publierLocation(utilisateur, bien.getId(), loyer);
                Dialogues.info(this, "Annonce n°" + a.getId() + " publiée : " + a);
            }
        });
        ajouterAction("Publier en vente…", bien -> {
            Double prix = demanderMontant("Prix de vente (DT) pour « " + bien.getTitre() + " » :");
            if (prix != null) {
                Annonce a = ctx.getBienService().publierVente(utilisateur, bien.getId(), prix);
                Dialogues.info(this, "Annonce n°" + a.getId() + " publiée : " + a);
            }
        });
        ajouterAction("Supprimer", bien -> ctx.getBienService().supprimerBien(utilisateur, bien.getId()));
    }

    /** Renvoie null si l'utilisateur annule ; une saisie non numérique est signalée par Dialogues. */
    private Double demanderMontant(String question) {
        String saisie = JOptionPane.showInputDialog(this, question);
        if (saisie == null || saisie.isBlank()) {
            return null;
        }
        return Double.parseDouble(saisie.trim().replace(',', '.'));
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getBienService().mesBiens(utilisateur), b -> new Object[] {
            b.getId(), b.getType(), b.getTitre(), b.getVille(), b.getSurface(), b.getCaracteristiques(),
            b.estLouable() ? "oui" : "non", b.estVendable() ? "oui" : "non"
        });
    }
}
