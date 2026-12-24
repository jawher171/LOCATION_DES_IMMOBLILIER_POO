package ui;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import model.Format;
import model.Paiement;
import model.Utilisateur;
import service.Contexte;
import templatemethod.Contrat;
import templatemethod.ContratLocation;

/**
 * Contrats et paiements, pour le client (vueClient = true) ou le propriétaire (false).
 * En haut les contrats avec leur état (State), en bas l'historique des paiements (RG-13).
 * Branchements :
 * - client : enregistrerPaiement (Template Method Contrat.payer + Strategy), activerContrat,
 *   resilierContrat, annulerVente ;
 * - propriétaire : confirmerEspeces, activerContrat, resilierContrat, expirerContrat.
 */
public class OngletContrats extends OngletTableau<Contrat> {

    private static final long serialVersionUID = 1L;

    private final transient TableauObjets<Paiement> historique =
            new TableauObjets<>("N°", "Date", "Montant (DT)", "Mode", "Référence", "Statut", "Détails");

    public OngletContrats(PanneauEspace espace, Contexte ctx, Utilisateur u, boolean vueClient) {
        super(espace, ctx, u, "N°", "Nature", "Bien", "Client", "Tarif (Decorator)", "Montant (DT)", "Mode", "Période", "État");

        // On remplace la mise en page de la classe mère : contrats en haut, historique en bas.
        JPanel bas = new JPanel(new BorderLayout());
        bas.setBorder(BorderFactory.createTitledBorder("Historique des paiements du contrat sélectionné"));
        bas.add(historique.enDefilement(), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableau.enDefilement(), bas);
        split.setResizeWeight(0.55);
        removeAll();
        add(split, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);

        tableau.quandSelection(this::rafraichirHistorique);

        if (vueClient) {
            JComboBox<String> mode = new JComboBox<>(new String[] {"(mode du contrat)", "Bancaire", "Espèces", "Cryptomonnaie"});
            boutons.add(new JLabel("Mode :"));
            boutons.add(mode);
            ajouterAction("Payer", c -> {
                String choisi = mode.getSelectedIndex() == 0 ? null : (String) mode.getSelectedItem();
                Paiement p = ctx.getTransactionService().enregistrerPaiement(utilisateur, c.getId(), choisi);
                Dialogues.info(this, p + "\nContrat : " + c.getNomEtat()
                        + (p.getStatut() == model.StatutPaiement.EN_ATTENTE
                                ? "\n(En attente de confirmation par le propriétaire.)" : ""));
            });
            ajouterAction("Activer (location)", c ->
                    ctx.getTransactionService().activerContrat(utilisateur, c.getId()));
            ajouterAction("Résilier (location)", c ->
                    ctx.getTransactionService().resilierContrat(utilisateur, c.getId()));
            ajouterAction("Annuler (vente)", c ->
                    ctx.getTransactionService().annulerVente(utilisateur, c.getId()));
        } else {
            JButton confirmer = new JButton("Confirmer le paiement en espèces sélectionné");
            confirmer.addActionListener(e -> {
                Paiement p = historique.getSelection();
                if (Dialogues.selectionRequise(this, p)) {
                    Dialogues.executer(this, () -> {
                        ctx.getTransactionService().confirmerEspeces(utilisateur, p.getId());
                        Dialogues.info(this, p.toString());
                    });
                    espace.rafraichirTout();
                }
            });
            boutons.add(confirmer);
            ajouterAction("Activer (location)", c ->
                    ctx.getTransactionService().activerContrat(utilisateur, c.getId()));
            ajouterAction("Résilier (location)", c ->
                    ctx.getTransactionService().resilierContrat(utilisateur, c.getId()));
            ajouterAction("Expirer (location)", c ->
                    ctx.getTransactionService().expirerContrat(utilisateur, c.getId()));
        }
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getTransactionService().contratsDe(utilisateur), c -> new Object[] {
            c.getId(), c.getLibelle(), c.getBien().getTitre(), c.getClient(), c.getTarif().getDescription(),
            Format.montant(c.getMontant()), c.getStrategie().getNomMode(), periode(c), c.getNomEtat()
        });
        rafraichirHistorique();
    }

    private void rafraichirHistorique() {
        Contrat c = tableau.getSelection();
        List<Paiement> paiements = c == null ? List.of() : ctx.getTransactionService().historique(utilisateur, c.getId());
        historique.remplir(paiements, p -> new Object[] {
            p.getId(), p.getDate(), Format.montant(p.getMontant()), p.getMode(), p.getReference(),
            p.getStatut(), p.getInfosSpecifiques()
        });
    }

    private static String periode(Contrat c) {
        if (c instanceof ContratLocation l && l.getDateDebut() != null) {
            return l.getDateDebut() + " → " + l.getDateFin();
        }
        return "-";
    }
}
