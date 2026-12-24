package ui;

import builder.BienImmobilier;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.TypeBien;
import model.Utilisateur;
import service.Contexte;

/**
 * Formulaire d'ajout d'un bien : champs communs + champs propres au type choisi.
 * L'interface ne construit PAS le bien : elle remplit une Map de clés/valeurs et appelle
 * BienService.ajouterBien(u, type, donnees), qui passe par BienFactory (Simple Factory).
 * Les clés sont celles attendues par la fabrique (les mêmes qu'en console).
 */
public class DialogueAjoutBien extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JComboBox<TypeBien> type = new JComboBox<>(TypeBien.values());
    private final JPanel specifiques = new JPanel(new GridLayout(0, 2, 6, 6));
    /** Champs affichés pour le type courant : clé de la fabrique -> composant de saisie. */
    private final transient Map<String, JComponent> champs = new LinkedHashMap<>();
    private final transient Map<String, JTextField> communs = new LinkedHashMap<>();

    public DialogueAjoutBien(Window parent, Contexte ctx, Utilisateur u) {
        super(parent, "Ajouter un bien", ModalityType.APPLICATION_MODAL);

        JPanel haut = new JPanel(new GridLayout(0, 2, 6, 6));
        haut.setBorder(BorderFactory.createTitledBorder("Informations communes"));
        haut.add(new JLabel("Type de bien :"));
        haut.add(type);
        String[][] libelles = {
            {"titre", "Titre"}, {"description", "Description"}, {"adresse", "Adresse"},
            {"ville", "Ville"}, {"surface", "Surface (m²)"}
        };
        for (String[] l : libelles) {
            JTextField champ = new JTextField(18);
            communs.put(l[0], champ);
            haut.add(new JLabel(l[1] + " :"));
            haut.add(champ);
        }
        specifiques.setBorder(BorderFactory.createTitledBorder("Caractéristiques propres au type"));

        JButton ajouter = new JButton("Ajouter");
        ajouter.addActionListener(e -> {
            boolean ok = Dialogues.executer(this, () -> {
                BienImmobilier bien = ctx.getBienService().ajouterBien(u, (TypeBien) type.getSelectedItem(), donnees());
                Dialogues.info(this, "Bien n°" + bien.getId() + " ajouté : " + bien + "\n" + bien.getCaracteristiques());
            });
            if (ok) {
                dispose();
            }
        });
        JButton annuler = new JButton("Annuler");
        annuler.addActionListener(e -> dispose());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bas.add(annuler);
        bas.add(ajouter);

        type.addActionListener(e -> construireChampsSpecifiques());
        construireChampsSpecifiques();

        JPanel contenu = new JPanel(new BorderLayout(6, 6));
        contenu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contenu.add(haut, BorderLayout.NORTH);
        contenu.add(specifiques, BorderLayout.CENTER);
        contenu.add(bas, BorderLayout.SOUTH);
        setContentPane(contenu);
        pack();
        setLocationRelativeTo(parent);
    }

    /** Affiche les champs attendus par la fabrique pour le type sélectionné. */
    private void construireChampsSpecifiques() {
        champs.clear();
        specifiques.removeAll();
        switch ((TypeBien) type.getSelectedItem()) {
            case APPARTEMENT -> {
                texte("nbPieces", "Nombre de pièces");
                texte("etage", "Étage");
                coche("ascenseur", "Ascenseur");
            }
            case STUDIO -> coche("meuble", "Meublé");
            case MAISON -> {
                texte("nbPieces", "Nombre de pièces");
                coche("jardin", "Jardin");
            }
            case VILLA -> {
                texte("nbPieces", "Nombre de pièces");
                texte("nbChambres", "Nombre de chambres");
                coche("jardin", "Jardin");
                coche("garage", "Garage");
            }
            case VILLA_HAUT_STANDING -> {
                texte("nbPieces", "Nombre de pièces");
                texte("nbChambres", "Nombre de chambres");
                coche("jardin", "Jardin");
                coche("garage", "Garage");
                coche("piscine", "Piscine");
                coche("domotique", "Domotique");
                coche("vueMer", "Vue sur mer");
            }
            case TERRAIN -> {
                coche("constructible", "Constructible");
                coche("viabilise", "Viabilisé");
            }
            case LOCAL_COMMERCIAL -> {
                coche("vitrine", "Vitrine");
                coche("parking", "Parking");
            }
        }
        specifiques.revalidate();
        specifiques.repaint();
        pack();
    }

    private void texte(String cle, String libelle) {
        JTextField champ = new JTextField(6);
        champs.put(cle, champ);
        specifiques.add(new JLabel(libelle + " :"));
        specifiques.add(champ);
    }

    private void coche(String cle, String libelle) {
        JCheckBox champ = new JCheckBox(libelle);
        champs.put(cle, champ);
        specifiques.add(champ);
        specifiques.add(new JLabel());
    }

    private Map<String, String> donnees() {
        Map<String, String> donnees = new LinkedHashMap<>();
        for (Map.Entry<String, JTextField> e : communs.entrySet()) {
            if (!e.getValue().getText().isBlank()) {
                donnees.put(e.getKey(), e.getValue().getText().trim());
            }
        }
        for (Map.Entry<String, JComponent> e : champs.entrySet()) {
            if (e.getValue() instanceof JCheckBox c) {
                donnees.put(e.getKey(), c.isSelected() ? "oui" : "non");
            } else if (e.getValue() instanceof JTextField t && !t.getText().isBlank()) {
                donnees.put(e.getKey(), t.getText().trim());
            }
        }
        return donnees;
    }
}
