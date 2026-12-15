package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** JTable non modifiable qui garde la liste des objets affichés : une ligne = un objet. */
public class TableauObjets<T> {

    private final DefaultTableModel modele;
    private final JTable table;
    private final List<T> objets = new ArrayList<>();

    public TableauObjets(String... colonnes) {
        modele = new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        table = new JTable(modele) {
            private static final long serialVersionUID = 1L;

            /** Infobulle : affiche le texte complet d'une cellule tronquée. */
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int ligne = rowAtPoint(e.getPoint());
                int colonne = columnAtPoint(e.getPoint());
                if (ligne < 0 || colonne < 0) {
                    return null;
                }
                Object valeur = getValueAt(ligne, colonne);
                return valeur == null ? null : valeur.toString();
            }
        };
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);
        table.getTableHeader().setReorderingAllowed(false);
    }

    /** Remplace le contenu ; « ligne » transforme un objet en valeurs de colonnes. */
    public void remplir(List<? extends T> liste, Function<T, Object[]> ligne) {
        T selection = getSelection();
        objets.clear();
        modele.setRowCount(0);
        for (T objet : liste) {
            objets.add(objet);
            modele.addRow(ligne.apply(objet));
        }
        int index = objets.indexOf(selection);
        if (index >= 0) {
            table.setRowSelectionInterval(index, index);
        }
    }

    public T getSelection() {
        int index = table.getSelectedRow();
        return index < 0 ? null : objets.get(index);
    }

    public void quandSelection(Runnable action) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                action.run();
            }
        });
    }

    public JScrollPane enDefilement() {
        return new JScrollPane(table);
    }
}
