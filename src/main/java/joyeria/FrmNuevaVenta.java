package joyeria;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Ventana para registrar una venta: cliente, vendedor, productos, cantidades y total (SQL Server). */
public class FrmNuevaVenta extends JDialog {
    private final JComboBox<String> cboCliente = new JComboBox<>();
    private final JComboBox<String> cboProducto = new JComboBox<>();
    private final JTextField txtPrecio = Estilo.soloLectura("", 8);
    private final JTextField txtDisponible = Estilo.soloLectura("", 6);
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel detalle = Estilo.modelo(
            new String[]{"Producto", "Precio (L)", "Cantidad", "Subtotal (L)"}, new Object[0][]);
    private final JTable tabla = Estilo.tabla(detalle);
    private final List<String> codigos = new ArrayList<>();   // código de cada producto de la tabla "detalle"
    private final JLabel lblTotal = new JLabel();
    private final String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

    public FrmNuevaVenta(Window dueno) {
        super(dueno, "Nueva venta", ModalityType.APPLICATION_MODAL);
        setSize(980, 680);
        setLocationRelativeTo(dueno);
        getContentPane().setBackground(Estilo.FONDO);

        try {
            Repositorio.cargarProductos(Datos.productos);
            Repositorio.cargarClientes(Datos.clientes);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // --- Parte de arriba: datos de la venta, cliente y producto ---
        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.setOpaque(false);

        JPanel fila1 = fila();
        fila1.add(Estilo.etiqueta("N.º de venta"));
        fila1.add(Estilo.soloLectura("Automático", 8));
        fila1.add(Estilo.etiqueta("Fecha"));
        fila1.add(Estilo.soloLectura(fecha, 9));
        fila1.add(Estilo.etiqueta("Vendedor"));
        fila1.add(Estilo.soloLectura(Sesion.nombre, 16));

        JPanel fila2 = fila();
        cboCliente.setPreferredSize(new Dimension(260, 32));
        llenarClientes();
        JButton btnNuevoCliente = Estilo.boton("Nuevo cliente", "claro");
        btnNuevoCliente.addActionListener(e -> nuevoCliente());
        if (!Sesion.puedeAgregar()) {   // el vendedor solo puede vender a clientes ya existentes
            Estilo.bloquear(btnNuevoCliente, "Solo un trabajador o el administrador puede agregar clientes");
        }
        fila2.add(Estilo.etiqueta("Cliente"));
        fila2.add(cboCliente);
        fila2.add(btnNuevoCliente);

        JPanel panelProducto = Estilo.panelBlanco();
        panelProducto.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        for (int i = 0; i < Datos.productos.getRowCount(); i++) cboProducto.addItem(Datos.productos.getValueAt(i, 1).toString());
        cboProducto.setPreferredSize(new Dimension(200, 32));
        cboProducto.addActionListener(e -> actualizarProducto());
        spnCantidad.setPreferredSize(new Dimension(70, 32));
        JButton btnAgregar = Estilo.boton("Agregar", "normal");
        btnAgregar.addActionListener(e -> agregar());
        panelProducto.add(Estilo.subtitulo("Agregar producto:"));
        panelProducto.add(cboProducto);
        panelProducto.add(Estilo.etiqueta("Precio"));
        panelProducto.add(txtPrecio);
        panelProducto.add(Estilo.etiqueta("Disponible"));
        panelProducto.add(txtDisponible);
        panelProducto.add(Estilo.etiqueta("Cantidad"));
        panelProducto.add(spnCantidad);
        panelProducto.add(btnAgregar);

        arriba.add(fila1);
        arriba.add(Box.createVerticalStrut(8));
        arriba.add(fila2);
        arriba.add(Box.createVerticalStrut(8));
        arriba.add(panelProducto);

        // --- Parte de abajo: total y botones ---
        JPanel abajo = new JPanel();
        abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
        abajo.setOpaque(false);

        JPanel filaTotal = new JPanel(new BorderLayout());
        filaTotal.setOpaque(false);
        JButton btnQuitar = Estilo.boton("Quitar producto", "rojo");
        btnQuitar.addActionListener(e -> quitar());
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTotal.setForeground(Estilo.AZUL);
        filaTotal.add(btnQuitar, BorderLayout.WEST);
        filaTotal.add(lblTotal, BorderLayout.EAST);

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filaBotones.setOpaque(false);
        JButton btnCancelar = Estilo.boton("Cancelar", "claro");
        JButton btnRegistrar = Estilo.boton("Registrar venta", "normal");
        btnCancelar.addActionListener(e -> dispose());
        btnRegistrar.addActionListener(e -> registrar());
        filaBotones.add(btnCancelar);
        filaBotones.add(btnRegistrar);

        abajo.add(filaTotal);
        abajo.add(Box.createVerticalStrut(10));
        abajo.add(filaBotones);

        raiz.add(arriba, BorderLayout.NORTH);
        raiz.add(new JScrollPane(tabla), BorderLayout.CENTER);
        raiz.add(abajo, BorderLayout.SOUTH);
        setContentPane(raiz);

        actualizarProducto();
        actualizarTotal();
    }

    private JPanel fila() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setOpaque(false);
        return p;
    }

    /** Llena la lista de clientes. El cliente de la fila i del modelo es el item i+1 de la lista. */
    private void llenarClientes() {
        cboCliente.removeAllItems();
        cboCliente.addItem("Seleccione cliente...");
        for (int i = 0; i < Datos.clientes.getRowCount(); i++) cboCliente.addItem(Datos.clientes.getValueAt(i, 1).toString());
    }

    private void nuevoCliente() {
        new FrmNuevoCliente(this, "Nuevo cliente", v -> {
            try {
                Repositorio.insertarCliente(v);
                Repositorio.cargarClientes(Datos.clientes);
                llenarClientes();
                cboCliente.setSelectedIndex(cboCliente.getItemCount() - 1);   // el nuevo queda al final
                return true;
            } catch (SQLException e) {
                Repositorio.mostrarError(this, e);
                return false;
            }
        }).setVisible(true);
    }

    /** Cantidad que todavía se puede vender del producto de la fila p (existencia menos lo ya agregado). */
    private int disponible(int p) {
        String codigo = Datos.productos.getValueAt(p, 0).toString();
        int existencia = (Integer) Datos.productos.getValueAt(p, 4);
        for (int i = 0; i < detalle.getRowCount(); i++) {
            if (codigos.get(i).equals(codigo)) existencia -= (Integer) detalle.getValueAt(i, 2);
        }
        return existencia;
    }

    private void actualizarProducto() {
        int p = cboProducto.getSelectedIndex();
        if (p < 0) return;
        txtPrecio.setText(String.format("%.2f", (Double) Datos.productos.getValueAt(p, 3)));
        txtDisponible.setText(String.valueOf(disponible(p)));
    }

    private double total() {
        double total = 0;
        for (int i = 0; i < detalle.getRowCount(); i++) total += (Double) detalle.getValueAt(i, 3);
        return total;
    }

    private void actualizarTotal() {
        lblTotal.setText(String.format("TOTAL: L %.2f", total()));
    }

    private void agregar() {
        int p = cboProducto.getSelectedIndex();
        if (p < 0) return;
        int cantidad = (Integer) spnCantidad.getValue();
        if (cantidad > disponible(p)) {
            JOptionPane.showMessageDialog(this, "No hay suficientes existencias de "
                    + cboProducto.getSelectedItem() + ".", "Sin existencias", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double precio = (Double) Datos.productos.getValueAt(p, 3);
        detalle.addRow(new Object[]{cboProducto.getSelectedItem(), precio, cantidad, precio * cantidad});
        codigos.add(Datos.productos.getValueAt(p, 0).toString());
        spnCantidad.setValue(1);
        actualizarProducto();
        actualizarTotal();
    }

    private void quitar() {
        int f = tabla.getSelectedRow();
        if (f < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione el producto que desea quitar.");
            return;
        }
        detalle.removeRow(f);
        codigos.remove(f);
        actualizarProducto();
        actualizarTotal();
    }

    private void registrar() {
        if (cboCliente.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.", "Falta el cliente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (detalle.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto.", "Venta vacía", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String codigoCliente = Datos.clientes.getValueAt(cboCliente.getSelectedIndex() - 1, 0).toString();
        List<String[]> items = new ArrayList<>();
        for (int i = 0; i < detalle.getRowCount(); i++) {
            items.add(new String[]{codigos.get(i), detalle.getValueAt(i, 2).toString()});
        }
        try {
            int numero = Repositorio.registrarVenta(codigoCliente, items);
            JOptionPane.showMessageDialog(this, String.format("Venta N.º %04d registrada.\nTotal: L %.2f", numero, total()));
            dispose();
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }
}
