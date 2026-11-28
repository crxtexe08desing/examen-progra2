// Ref: P2-7B-ORION
package windows;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import ui.components.MyButton;
import ui.components.MyPanel;
import ui.components.MyTable;
import ui.components.MyTextField;
import ui.themes.BaseTheme;

/**
 * Ventana de notas. Solo arma la interfaz y reacciona a los eventos;
 * leer o modificar los datos es responsabilidad de MyTable.
 */
public class GradesWindow extends JFrame {

    private static final String AVERAGE_PREFIX = "Promedio (7B): ";
    private static final String NO_GRADES_TEXT = "No hay notas";
    private static final int MIN_GRADE = 0;
    private static final int MAX_GRADE = 100;

    private final BaseTheme baseTheme = new BaseTheme();

    private MyTable table;
    private MyTextField subjectField;
    private MyTextField gradeField;
    private JLabel averageLabel;

    public GradesWindow() {
        setTitle("Grades Window");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(520, 620));

        getContentPane().setBackground(baseTheme.primaryBase());

        MyPanel panel = new MyPanel(baseTheme, 10, new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(panel);

        // mock data
        String[] columns = { "Subject", "Grade" };
        Object[][] data = {
                { "Math", 85 },
                { "Science", 72 },
                { "History", 64 },
                { "Programming", 95 },
                { "English", 48 }
        };
        table = new MyTable(columns, data, baseTheme);
        JScrollPane scrollPane = table.inScrollPane();
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buildControlsPanel(), BorderLayout.SOUTH);

        updateAverageLabel(); // promedio inicial

        // Todo se agrega ANTES de mostrar la ventana
        setVisible(true);
    }

    // =========================
    // CONSTRUCCION DE LA UI
    // =========================

    /** Panel inferior: formulario arriba, botones y promedio abajo. */
    private MyPanel buildControlsPanel() {
        MyPanel controlsPanel = createSubPanel(new BorderLayout(0, 12));

        // Subpanel 1: materia + nota + Agregar (se reparten el ancho al redimensionar)
        MyPanel formPanel = createSubPanel(new GridLayout(1, 3, 10, 0));
        subjectField = new MyTextField("Materia", baseTheme);
        gradeField = new MyTextField("Nota (0-100)", baseTheme);
        MyButton addButton = createButton("Agregar");
        formPanel.add(subjectField);
        formPanel.add(gradeField);
        formPanel.add(addButton);

        // Subpanel 2: botones a la izquierda, promedio a la derecha
        MyPanel actionsPanel = createSubPanel(new BorderLayout(15, 0));
        MyPanel buttonsPanel = createSubPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        MyButton deleteButton = createButton("Borrar");
        MyButton averageButton = createButton("Promedio");
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(averageButton);

        averageLabel = new JLabel(AVERAGE_PREFIX + NO_GRADES_TEXT);
        averageLabel.setForeground(baseTheme.textOverColor());
        averageLabel.setFont(baseTheme.font(Font.BOLD, 16));
        averageLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        actionsPanel.add(buttonsPanel, BorderLayout.WEST);
        actionsPanel.add(averageLabel, BorderLayout.CENTER);

        controlsPanel.add(formPanel, BorderLayout.NORTH);
        controlsPanel.add(actionsPanel, BorderLayout.CENTER);

        // Eventos
        addButton.addActionListener(event -> addGrade());
        subjectField.addActionListener(event -> addGrade()); // Enter agrega
        gradeField.addActionListener(event -> addGrade());
        deleteButton.addActionListener(event -> deleteSelectedGrade());
        averageButton.addActionListener(event -> updateAverageLabel());

        return controlsPanel;
    }

    /** Panel interno sin borde blanco para que no se dibujen cajas dentro de cajas. */
    private MyPanel createSubPanel(LayoutManager layout) {
        MyPanel subPanel = new MyPanel(baseTheme, 10, layout);
        subPanel.setBorderColor(null);
        return subPanel;
    }

    private MyButton createButton(String text) {
        MyButton button = new MyButton(text, baseTheme, 10);
        button.setPreferredSize(new Dimension(110, 38));
        return button;
    }

    // =========================
    // ACCIONES
    // =========================

    private void addGrade() {
        // trim() + colapsar espacios repetidos: "  Art   Design " -> "Art Design"
        String subject = subjectField.getText().trim().replaceAll("\\s+", " ");
        String gradeText = gradeField.getText().trim();

        if (subject.isEmpty()) {
            showInvalidData("La materia no puede estar vacía.", subjectField);
            return;
        }
        if (gradeText.isEmpty()) {
            showInvalidData("Ingresa una nota.", gradeField);
            return;
        }

        final int grade;
        try {
            grade = Integer.parseInt(gradeText);
        } catch (NumberFormatException exception) {
            showInvalidData("La nota debe ser un número entero (sin letras ni decimales).", gradeField);
            return;
        }

        if (grade < MIN_GRADE || grade > MAX_GRADE) {
            showInvalidData("La nota debe estar entre " + MIN_GRADE + " y " + MAX_GRADE + ".", gradeField);
            return;
        }

        table.addRow(new Object[] { subject, grade });

        subjectField.setText("");
        gradeField.setText("");
        subjectField.requestFocusInWindow();

        updateAverageLabel(); // extra +5: el promedio se actualiza al agregar
    }

    private void deleteSelectedGrade() {
        if (table.removeSelectedRow()) {
            updateAverageLabel(); // extra +5: el promedio se actualiza al borrar
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una nota para borrar.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateAverageLabel() {
        if (table.getRowCount() == 0) {
            averageLabel.setText(AVERAGE_PREFIX + NO_GRADES_TEXT);
        } else {
            averageLabel.setText(AVERAGE_PREFIX + String.format("%.2f", table.getAverage()));
        }
    }

    private void showInvalidData(String message, MyTextField fieldToFocus) {
        JOptionPane.showMessageDialog(this, message, "Dato inválido", JOptionPane.ERROR_MESSAGE);
        fieldToFocus.requestFocusInWindow();
    }
}
