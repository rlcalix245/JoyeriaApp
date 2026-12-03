package joyeria;

import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.*;

/**
 * Ventana de lista genérica: 3 botones arriba, búsqueda y tabla.
 * La usan Productos, Clientes, Empleados y Ventas; cada una define qué hace cada botón.
 */
public abstract class BaseLista extends JFrame {
    protected final DefaultTableModel modelo;
    protected final JTable tabla;
    private final TableRowSorter<DefaultTableModel> filtro;
    private final JTextField txtBuscar = Estilo.campo(22);

    public BaseLista(String titulo, DefaultTableModel modelo, String[] botones, String etiquetaBusqueda) {
        super(titulo);
        this.modelo = modelo;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Estilo.configurar(this, 860, 480);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.setOpaque(false);

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filaBotones.setOpaque(false);
        JButton b1 = Estilo.boton(botones[0], "normal");
        JButton b2 = Estilo.boton(botones[1], "claro");
        JButton b3 = Estilo.boton(botones[2], "rojo");
        b1.addActionListener(e -> accion1());
        b2.addActionListener(e -> accion2());
        b3.addActionListener(e -> accion3());
        // Modificar, eliminar y similares: solo el administrador
        if (!Sesion.puedeModificar()) {
            Estilo.bloquear(b2, "Solo el administrador puede usar esta opción");
            Estilo.bloquear(b3, "Solo el administrador puede usar esta opción");
        }
        filaBotones.add(b1);
        filaBotones.add(b2);
        filaBotones.add(b3);

        JPanel filaBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filaBusqueda.setOpaque(false);
        JButton buscar = Estilo.boton("Buscar", "claro");
        JButton todos = Estilo.boton("Ver todos", "claro");
        buscar.addActionListener(e -> filtrar());
        todos.addActionListener(e -> { txtBuscar.setText(""); filtro_quitar(); });
        txtBuscar.addActionListener(e -> filtrar());
        filaBusqueda.add(Estilo.etiqueta(etiquetaBusqueda));
        filaBusqueda.add(txtBuscar);
        filaBusqueda.add(buscar);
        filaBusqueda.add(todos);

        arriba.add(filaBotones);
        arriba.add(Box.createVerticalStrut(12));
        arriba.add(filaBusqueda);

        tabla = Estilo.tabla(modelo);
        filtro = new TableRowSorter<>(modelo);
        tabla.setRowSorter(filtro);

        raiz.add(arriba, BorderLayout.NORTH);
        raiz.add(new JScrollPane(tabla), BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private void filtrar() {
        String t = txtBuscar.getText().trim();
        filtro.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
    }

    private void filtro_quitar() { filtro.setRowFilter(null); }

    /** Fila seleccionada en el modelo, o -1 si no hay (y avisa al usuario). */
    protected int filaSeleccionada() {
        int v = tabla.getSelectedRow();
        if (v < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila de la tabla.");
            return -1;
        }
        return tabla.convertRowIndexToModel(v);
    }

    protected boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Dato incorrecto", JOptionPane.ERROR_MESSAGE);
    }

    protected abstract void accion1();
    protected abstract void accion2();
    protected abstract void accion3();
}
