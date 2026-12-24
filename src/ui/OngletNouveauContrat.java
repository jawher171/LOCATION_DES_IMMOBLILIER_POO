package ui;

import factorymethod.Demande;
import factorymethod.DemandeLocation;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Format;
import model.Utilisateur;
import service.Contexte;
import templatemethod.Contrat;

/**
 * Client : création d'un contrat à partir d'une demande acceptée.
 * Branchement : TransactionService.creerContrat(u, idDemande, mode, debut, fin, options).
 * - Factory Method : c'est la demande qui choisit ContratLocation ou ContratVente.
 * - Strategy : le mode choisi ici devient la stratégie unique du contrat.
 * - Decorator : chaque option cochée enveloppe le tarif ; le montant affiché vient de getMontant().
 * Les dates et options sont désactivées pour une offre d'achat (simple confort d'affichage :
 * la vraie règle RG-12 est vérifiée par OffreAchat.creerContrat).
 */
public class OngletNouveauContrat extends OngletTableau<Demande> {

    private static final long serialVersionUID = 1L;

    private final JComboBox<String> mode = new JComboBox<>(new String[] {"Bancaire", "Espèces", "Cryptomonnaie"});
    private final JTextField debut = new JTextField(LocalDate.now().toString());
    private final JTextField fin = new JTextField(LocalDate.now().plusYears(1).toString());
    private final JCheckBox charges = new JCheckBox("Charges");
    private final JTextField montantCharges = new JTextField("50");
    private final JCheckBox parking = new JCheckBox("Parking");
    private final JTextField montantParking = new JTextField("30");
    private final JCheckBox assurance = new JCheckBox("Assurance");
    private final JTextField montantAssurance = new JTextField("20");

    public OngletNouveauContrat(PanneauEspace espace, Contexte ctx, Utilisateur u) {
        super(espace, ctx, u, "N°", "Nature", "Annonce", "Prix de base (DT)", "État", "Contrat");

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 6, 6));
        formulaire.setBorder(BorderFactory.createTitledBorder("Contrat pour la demande sélectionnée"));
        formulaire.add(new JLabel("Mode de paiement :"));
        formulaire.add(mode);
        formulaire.add(new JLabel("Date de début (AAAA-MM-JJ) :"));
        formulaire.add(debut);
        formulaire.add(new JLabel("Date de fin (AAAA-MM-JJ) :"));
        formulaire.add(fin);
        formulaire.add(charges);
        formulaire.add(montantCharges);
        formulaire.add(parking);
        formulaire.add(montantParking);
        formulaire.add(assurance);
        formulaire.add(montantAssurance);
        JButton creer = new JButton("Créer le contrat");
        creer.addActionListener(e -> creerContrat());
        formulaire.add(new JLabel());
        formulaire.add(creer);

        JPanel droite = new JPanel(new BorderLayout());
        droite.add(formulaire, BorderLayout.NORTH);
        add(droite, BorderLayout.EAST);

        tableau.quandSelection(this::adapterFormulaire);
        adapterFormulaire();
    }

    private void creerContrat() {
        Demande demande = tableau.getSelection();
        if (!Dialogues.selectionRequise(this, demande)) {
            return;
        }
        boolean location = demande instanceof DemandeLocation;
        Dialogues.executer(this, () -> {
            Map<String, Double> options = new LinkedHashMap<>();
            if (location) {
                ajouterSiCochee(options, charges, "charges", montantCharges);
                ajouterSiCochee(options, parking, "parking", montantParking);
                ajouterSiCochee(options, assurance, "assurance", montantAssurance);
            }
            LocalDate dateDebut = location ? LocalDate.parse(debut.getText().trim()) : null;
            LocalDate dateFin = location ? LocalDate.parse(fin.getText().trim()) : null;
            Contrat c = ctx.getTransactionService().creerContrat(utilisateur, demande.getId(),
                    (String) mode.getSelectedItem(), dateDebut, dateFin, options);
            Dialogues.info(this, Format.majuscule(c.getLibelle()) + " n°" + c.getId() + " créé.\n"
                    + "Tarif : " + c.getTarif().getDescription() + "\n"
                    + "Montant : " + Format.montant(c.getMontant()) + " DT - mode : " + c.getStrategie().getNomMode()
                    + "\nÉtat : " + c.getNomEtat() + "\n\nPayez-le depuis l'onglet « Mes contrats ».");
        });
        espace.rafraichirTout();
    }

    private static void ajouterSiCochee(Map<String, Double> options, JCheckBox case_, String nom, JTextField montant) {
        if (case_.isSelected()) {
            options.put(nom, Double.parseDouble(montant.getText().trim().replace(',', '.')));
        }
    }

    /** Dates et options n'ont de sens que pour une location. */
    private void adapterFormulaire() {
        boolean location = tableau.getSelection() instanceof DemandeLocation;
        for (javax.swing.JComponent c : new javax.swing.JComponent[] {
            debut, fin, charges, montantCharges, parking, montantParking, assurance, montantAssurance}) {
            c.setEnabled(location);
        }
    }

    @Override
    public void rafraichir() {
        tableau.remplir(ctx.getTransactionService().demandesDuClient(utilisateur), d -> new Object[] {
            d.getId(), d.getLibelle(), d.getAnnonce().getBien().getTitre(), Format.montant(d.getAnnonce().getPrix()),
            d.getNomEtat(), d.getContrat() == null ? "-" : "n°" + d.getContrat().getId()
        });
        adapterFormulaire();
    }
}
