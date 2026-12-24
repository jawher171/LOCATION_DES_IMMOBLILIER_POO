package ui;

import factorymethod.Demande;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Annonce;
import model.CriteresRecherche;
import model.Format;
import model.TypeBien;
import model.TypeOffre;
import model.Utilisateur;
import service.Contexte;

/**
 * Client : recherche avec filtres, puis « Envoyer une demande ».
 * Branchement : RechercheService.rechercher(criteres) et TransactionService.envoyerDemande(u, idAnnonce).
 * L'état de l'annonce (State) est affiché dans la dernière colonne.
 */
public class OngletRecherche extends OngletTableau<Annonce> {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Object> typeOffre = new JComboBox<>(new Object[] {"Tous", TypeOffre.LOCATION, TypeOffre.VENTE});
    private final JComboBox<Object> typeBien = new JComboBox<>();
    private final JTextField ville = new JTextField(10);
    private final JTextField prixMin = new JTextField(7);
    private final JTextField prixMax = new JTextField(7);

    public OngletRecherche(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Titre", "Type de bien", "Ville", "Offre", "Prix (DT)", "Propriétaire", "État");

        typeBien.addItem("Tous");
        for (TypeBien type : TypeBien.values()) {
            typeBien.addItem(type);
        }
        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtres.add(new JLabel("Offre :"));
        filtres.add(typeOffre);
        filtres.add(new JLabel("Type de bien :"));
        filtres.add(typeBien);
        filtres.add(new JLabel("Ville :"));
        filtres.add(ville);
        filtres.add(new JLabel("Prix min :"));
        filtres.add(prixMin);
        filtres.add(new JLabel("Prix max :"));
        filtres.add(prixMax);
        JButton rechercher = new JButton("Rechercher");
        rechercher.addActionListener(e -> rafraichir());
        filtres.add(rechercher);
        add(filtres, BorderLayout.NORTH);

        ajouterAction("Envoyer une demande", annonce -> {
            Demande d = ctx.getTransactionService().envoyerDemande(utilisateur, annonce.getId());
            Dialogues.info(this, "Votre " + d.getLibelle() + " n°" + d.getId() + " a été envoyée (état : " + d.getNomEtat() + ").");
        });
    }

    @Override
    public void rafraichir() {
        CriteresRecherche criteres;
        try {
            criteres = new CriteresRecherche(
                    typeOffre.getSelectedItem() instanceof TypeOffre t ? t : null,
                    ville.getText().isBlank() ? null : ville.getText(),
                    nombre(prixMin.getText()),
                    nombre(prixMax.getText()),
                    typeBien.getSelectedItem() instanceof TypeBien t ? t : null);
        } catch (NumberFormatException e) {
            Dialogues.erreur(this, "Prix invalide : saisissez un nombre.");
            return;
        }
        tableau.remplir(ctx.getRechercheService().rechercher(criteres), a -> new Object[] {
            a.getId(), a.getBien().getTitre(), a.getBien().getType(), a.getBien().getVille(),
            a.getTypeOffre().getLibelle(), Format.montant(a.getPrix()), a.getProprietaire(), a.getNomEtat()
        });
    }

    private static Double nombre(String texte) {
        return texte.isBlank() ? null : Double.valueOf(texte.trim().replace(',', '.'));
    }
}
