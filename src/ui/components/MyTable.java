// Ref: P2-7B-ORION
package ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import ui.themes.Theme;

public class MyTable extends JTable {
    // La nota se guarda en la segunda columna (indice 1): { materia, nota }
    private static final int GRADE_COLUMN = 1;

    private Theme theme;
    private DefaultTableModel model;

    public MyTable(String[] cStrings, Object[][] rData, Theme theme) {
        this.theme = theme;
        this.model = new DefaultTableModel(cStrings, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.setModel(this.model);

        setFont(theme.font(Font.PLAIN, 14));
        setRowHeight(32);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setBackground(theme.primaryBase());
        setForeground(theme.primary());
        setSelectionBackground(theme.buttonhoverColor());
        setSelectionForeground(theme.textOverColor());
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFocusable(false);
        styleCells();
        styleHeader();
        setData(rData);

    }

    private void styleCells() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(DefaultTableCellRenderer.CENTER);
        setDefaultRenderer(Object.class, renderer);
    }

    private void styleHeader() {
        JTableHeader header = getTableHeader();
        header.setBackground(theme.buttonBackgroudColor());
        header.setForeground(theme.buttonTextColor());
        header.setFont(theme.font(Font.BOLD, 14));
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
    }

    public void setData(Object[][] data) {
        model.setRowCount(0);
        for (Object[] row : data) {
            model.addRow(row);
        }
    }

    public void addRow(Object[] row) {
        model.addRow(row);
    }

    /**
     * Elimina la fila seleccionada de la tabla.
     *
     * @return true si elimino una fila; false si no habia ninguna seleccionada.
     */
    public boolean removeSelectedRow() {
        int selectedRow = getSelectedRow();
        if (selectedRow < 0) {
            return false;
        }
        // Convierte el indice de la vista al del modelo (seguro aunque haya orden/filtro).
        model.removeRow(convertRowIndexToModel(selectedRow));
        return true;
    }

    /**
     * Calcula el promedio de la columna de notas.
     * Con la tabla vacia devuelve 0.0 (sin dividir entre cero); quien lo muestre
     * debe revisar getRowCount() == 0 para mostrar "No hay notas".
     */
    public double getAverage() {
        int sum = 0;
        int counted = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            Integer grade = toGrade(model.getValueAt(row, GRADE_COLUMN));
            if (grade != null) {
                sum += grade;
                counted++;
            }
        }
        return counted == 0 ? 0.0 : (double) sum / counted;
    }

    /** Convierte el valor de una celda a nota entera; devuelve null si no es valido. */
    private Integer toGrade(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(value.toString().trim());
            } catch (NumberFormatException ignored) {
                // dato no numerico: no cuenta para el promedio
            }
        }
        return null;
    }

    public JScrollPane inScrollPane() {
        JScrollPane scrollPane = new JScrollPane(this);
        Color border = theme.buttonBorderColor();
        scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(border));
        scrollPane.getViewport().setBackground(theme.primaryBase());
        return scrollPane;
    }

}
