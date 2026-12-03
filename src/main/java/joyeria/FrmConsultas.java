package joyeria;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Consultas: productos disponibles, ventas realizadas, compras por cliente y pocas existencias (SQL Server). */
public class FrmConsultas extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DefaultTableModel mDisponibles = Estilo.modelo(
            new String[]{"Código", "Nombre", "Categoría", "Precio (L)", "Existencia"}, new Object[0][]);
    private final DefaultTableModel mVentas = Estilo.modelo(
            new String[]{"N.º venta", "Fecha", "Cliente", "Vendedor", "Total (L)"}, new Object[0][]);
    private final DefaultTableModel mCompras = Estilo.modelo(
            new String[]{"N.º venta", "Fecha", "Producto", "Cantidad", "Subtotal (L)"}, new Object[0][]);
    private final DefaultTableModel mPocas = Estilo.modelo(
            new String[]{"Código", "Nombre", "Categoría", "Existencia"}, new Object[0][]);

    private final JTextField txtDesde = Estilo.campo(9);
    private final JTextField txtHasta = Estilo.campo(9);
    private final JComboBox<String> cboCliente = new JComboBox<>();

    public FrmConsultas() {
        super("Consultas");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Estilo.configurar(this, 900, 560);

        try {
            Repositorio.cargarClientes(Datos.clientes);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
        for (int i = 0; i < Datos.clientes.getRowCount(); i++) cboCliente.addItem(Datos.clientes.getValueAt(i, 1).toString());

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilo.NEGRITA);
        pestanas.addTab("Productos disponibles", pestana(null, mDisponibles));
        pestanas.addTab("Ventas realizadas", pestana(barraVentas(), mVentas));
        pestanas.addTab("Compras por cliente", pestana(barraCliente(), mCompras));
        pestanas.addTab("Pocas existencias", pestana(null, mPocas));
        pestanas.addChangeListener(e -> cargar());

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        raiz.add(pestanas, BorderLayout.CENTER);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        abajo.setOpaque(false);
        JButton cerrar = Estilo.boton("Cerrar", "claro");
        cerrar.addActionListener(e -> dispose());
        abajo.add(cerrar);
        raiz.add(abajo, BorderLayout.SOUTH);
        setContentPane(raiz);

        cargar();
    }

    private JPanel pestana(JPanel barra, DefaultTableModel modelo) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Estilo.FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        if (barra != null) p.add(barra, BorderLayout.NORTH);
        p.add(new JScrollPane(Estilo.tabla(modelo)), BorderLayout.CENTER);
        return p;
    }

    private JPanel barraVentas() {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        b.setOpaque(false);
        JButton consultar = Estilo.boton("Consultar", "normal");
        consultar.addActionListener(e -> cargar());
        b.add(Estilo.etiqueta("Desde (dd/mm/aaaa)"));
        b.add(txtDesde);
        b.add(Estilo.etiqueta("Hasta"));
        b.add(txtHasta);
        b.add(consultar);
        return b;
    }

    private JPanel barraCliente() {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        b.setOpaque(false);
        JButton consultar = Estilo.boton("Consultar", "normal");
        consultar.addActionListener(e -> cargar());
        cboCliente.setPreferredSize(new Dimension(260, 32));
        b.add(Estilo.etiqueta("Cliente"));
        b.add(cboCliente);
        b.add(consultar);
        return b;
    }

    /** Vuelve a llenar las 4 tablas con los datos actuales de la base de datos. */
    private void cargar() {
        try {
            Repositorio.cargarDisponibles(mDisponibles);
            Repositorio.cargarPocasExistencias(mPocas);
            Repositorio.cargarVentasRango(mVentas, leerFecha(txtDesde), leerFecha(txtHasta));
            int c = cboCliente.getSelectedIndex();
            if (c >= 0) {
                Repositorio.cargarComprasCliente(mCompras, Datos.clientes.getValueAt(c, 0).toString());
            } else {
                mCompras.setRowCount(0);
            }
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    /** Lee una fecha escrita como dd/mm/aaaa; si está vacía o mal escrita devuelve null (sin filtro). */
    private LocalDate leerFecha(JTextField campo) {
        try {
            return LocalDate.parse(campo.getText().trim(), FMT);
        } catch (Exception e) {
            return null;
        }
    }
}
