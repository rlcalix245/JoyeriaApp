package joyeria;

import java.awt.*;
import java.util.function.Predicate;
import javax.swing.*;

/**
 * Ventana emergente genérica de formulario (la usan Nuevo producto, Nuevo cliente y Nuevo empleado).
 * opciones[i] == null  -> campo de texto;  opciones[i] = {...} -> lista desplegable.
 * alGuardar recibe los valores y devuelve true si todo está bien (entonces se cierra).
 */
public class BaseForm extends JDialog {
    private final JComponent[] campos;
    private final Predicate<String[]> alGuardar;

    public BaseForm(Window dueno, String titulo, String[] etiquetas, String[][] opciones,
                    Predicate<String[]> alGuardar) {
        super(dueno, titulo, ModalityType.APPLICATION_MODAL);
        this.alGuardar = alGuardar;
        this.campos = new JComponent[etiquetas.length];
        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 14));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel panel = Estilo.panelBlanco();
        panel.setLayout(new BorderLayout(0, 10));
        panel.add(Estilo.subtitulo("Datos"), BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new GridLayout(0, 2, 14, 10));
        rejilla.setBackground(Color.WHITE);
        for (int i = 0; i < etiquetas.length; i++) {
            if (opciones[i] != null) {
                JComboBox<String> combo = new JComboBox<>(opciones[i]);
                combo.setFont(Estilo.FUENTE);
                campos[i] = combo;
            } else if (etiquetas[i].equals("Contraseña")) {
                JPasswordField pw = new JPasswordField();
                pw.setPreferredSize(new Dimension(200, 32));
                campos[i] = pw;
            } else {
                campos[i] = Estilo.campo(14);
            }
            JPanel celda = new JPanel(new BorderLayout(0, 4));
            celda.setBackground(Color.WHITE);
            celda.add(Estilo.etiqueta(etiquetas[i]), BorderLayout.NORTH);
            celda.add(campos[i], BorderLayout.CENTER);
            rejilla.add(celda);
        }
        panel.add(rejilla, BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        JButton cancelar = Estilo.boton("Cancelar", "claro");
        JButton guardar = Estilo.boton("Guardar", "normal");
        cancelar.addActionListener(e -> dispose());
        guardar.addActionListener(e -> guardar());
        botones.add(cancelar);
        botones.add(guardar);
        add(botones, BorderLayout.SOUTH);

        pack();
        setSize(Math.max(getWidth(), 560), getHeight());
        setLocationRelativeTo(dueno);
    }

    /** Rellena el formulario (para Modificar). Los valores null o vacíos se dejan como están. */
    public void setValores(String[] valores) {
        for (int i = 0; i < campos.length && i < valores.length; i++) {
            if (valores[i] == null || valores[i].isEmpty()) continue;
            if (campos[i] instanceof JComboBox) ((JComboBox<?>) campos[i]).setSelectedItem(valores[i]);
            else if (campos[i] instanceof JTextField) ((JTextField) campos[i]).setText(valores[i]);
        }
    }

    private String[] getValores() {
        String[] v = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            if (campos[i] instanceof JComboBox) v[i] = ((JComboBox<?>) campos[i]).getSelectedItem().toString();
            else if (campos[i] instanceof JPasswordField) v[i] = new String(((JPasswordField) campos[i]).getPassword());
            else v[i] = ((JTextField) campos[i]).getText().trim();
        }
        return v;
    }

    private void guardar() {
        String[] v = getValores();
        for (String valor : v) {
            if (valor.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos.", "Faltan datos",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        if (alGuardar.test(v)) dispose();
    }
}
