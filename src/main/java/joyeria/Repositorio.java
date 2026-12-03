package joyeria;

import java.awt.Component;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/** Todo lo que se hace en SQL Server está aquí: consultas, inserts, updates y deletes. */
public class Repositorio {

    // ================= Utilidades =================

    private static void poner(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    /** Ejecuta un SELECT y llena la tabla con el resultado. */
    public static void cargar(DefaultTableModel m, String sql, Object... params) throws SQLException {
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            poner(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.getMetaData().getColumnCount();
                m.setRowCount(0);
                while (rs.next()) {
                    Object[] fila = new Object[n];
                    for (int i = 0; i < n; i++) {
                        Object o = rs.getObject(i + 1);
                        if (o instanceof BigDecimal) o = ((BigDecimal) o).doubleValue();
                        if (o == null) o = "";
                        fila[i] = o;
                    }
                    m.addRow(fila);
                }
            }
        }
    }

    /** Ejecuta INSERT, UPDATE o DELETE. */
    public static int ejecutar(String sql, Object... params) throws SQLException {
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            poner(ps, params);
            return ps.executeUpdate();
        }
    }

    /** Devuelve el primer dato del resultado como texto ("" si no hay). */
    public static String uno(String sql, Object... params) throws SQLException {
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            poner(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject(1) != null) return rs.getObject(1).toString();
                return "";
            }
        }
    }

    /** Muestra un mensaje entendible según el error de SQL Server. */
    public static void mostrarError(Component padre, SQLException e) {
        String msg;
        int codigo = e.getErrorCode();
        if (codigo == 2627 || codigo == 2601) {
            msg = "Ya existe un registro con ese código o usuario.";
        } else if (codigo == 547) {
            msg = "No se pudo completar: el registro tiene ventas relacionadas, o no hay existencias suficientes.";
        } else if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            msg = "No se pudo conectar a SQL Server.\nRevise los datos de la clase Conexion, que el servicio\n"
                + "esté iniciado y que el driver esté descargado.\n\n" + e.getMessage();
        } else {
            msg = e.getMessage();
        }
        JOptionPane.showMessageDialog(padre, msg, "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }

    // ================= Login =================

    public static boolean login(String usuario, String clave) throws SQLException {
        String sql = "SELECT IdEmpleado, NombreCompleto, TipoEmpleado FROM Empleados "
                   + "WHERE Usuario = ? AND Contrasena = ? AND Activo = 1";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, Seguridad.hash(clave));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                Sesion.idEmpleado = rs.getInt(1);
                Sesion.nombre = rs.getString(2);
                Sesion.tipo = rs.getString(3);
                return true;
            }
        }
    }

    // ================= Productos =================

    public static void cargarProductos(DefaultTableModel m) throws SQLException {
        cargar(m, "SELECT Codigo, Nombre, Categoria, Precio, Existencia FROM Productos ORDER BY IdProducto");
    }

    public static void insertarProducto(String[] v) throws SQLException {
        ejecutar("INSERT INTO Productos (Codigo, Nombre, Categoria, Precio, Existencia, StockMinimo) VALUES (?,?,?,?,?,?)",
                v[0], v[1], v[2], new BigDecimal(v[3]), Integer.parseInt(v[4]), Integer.parseInt(v[5]));
    }

    public static void actualizarProducto(String codigoViejo, String[] v) throws SQLException {
        ejecutar("UPDATE Productos SET Codigo=?, Nombre=?, Categoria=?, Precio=?, Existencia=?, StockMinimo=? WHERE Codigo=?",
                v[0], v[1], v[2], new BigDecimal(v[3]), Integer.parseInt(v[4]), Integer.parseInt(v[5]), codigoViejo);
    }

    public static void eliminarProducto(String codigo) throws SQLException {
        ejecutar("DELETE FROM Productos WHERE Codigo = ?", codigo);
    }

    // ================= Clientes =================

    public static void cargarClientes(DefaultTableModel m) throws SQLException {
        cargar(m, "SELECT Codigo, NombreCompleto, Telefono, Correo FROM Clientes ORDER BY IdCliente");
    }

    public static void insertarCliente(String[] v) throws SQLException {
        ejecutar("INSERT INTO Clientes (Codigo, NombreCompleto, Telefono, Correo) VALUES (?,?,?,?)", v[0], v[1], v[2], v[3]);
    }

    public static void actualizarCliente(String codigoViejo, String[] v) throws SQLException {
        ejecutar("UPDATE Clientes SET Codigo=?, NombreCompleto=?, Telefono=?, Correo=? WHERE Codigo=?",
                v[0], v[1], v[2], v[3], codigoViejo);
    }

    public static void eliminarCliente(String codigo) throws SQLException {
        ejecutar("DELETE FROM Clientes WHERE Codigo = ?", codigo);
    }

    // ================= Empleados =================

    public static void cargarEmpleados(DefaultTableModel m) throws SQLException {
        cargar(m, "SELECT CodigoEmpleado, NombreCompleto, TipoEmpleado, Telefono, Usuario, "
                + "CASE WHEN Activo = 1 THEN 'Activo' ELSE 'Inactivo' END FROM Empleados ORDER BY IdEmpleado");
    }

    /** v = {código, nombre, tipo, teléfono, usuario, contraseña, correo, estado} */
    public static void insertarEmpleado(String[] v) throws SQLException {
        ejecutar("INSERT INTO Empleados (CodigoEmpleado, NombreCompleto, TipoEmpleado, Telefono, Correo, Usuario, Contrasena, Activo) "
                + "VALUES (?,?,?,?,?,?,?,?)",
                v[0], v[1], v[2], v[3], v[6], v[4], Seguridad.hash(v[5]), v[7].equals("Activo"));
    }

    public static void actualizarEmpleado(String codigoViejo, String[] v) throws SQLException {
        ejecutar("UPDATE Empleados SET CodigoEmpleado=?, NombreCompleto=?, TipoEmpleado=?, Telefono=?, Correo=?, "
                + "Usuario=?, Contrasena=?, Activo=? WHERE CodigoEmpleado=?",
                v[0], v[1], v[2], v[3], v[6], v[4], Seguridad.hash(v[5]), v[7].equals("Activo"), codigoViejo);
    }

    public static void desactivarEmpleado(String codigo) throws SQLException {
        ejecutar("UPDATE Empleados SET Activo = 0 WHERE CodigoEmpleado = ?", codigo);
    }

    // ================= Ventas =================

    private static final String NUMERO_VENTA = "RIGHT('0000' + CAST(%s AS VARCHAR(10)), 4)";

    public static void cargarVentas(DefaultTableModel m) throws SQLException {
        cargar(m, "SELECT " + String.format(NUMERO_VENTA, "v.IdVenta") + ", CONVERT(VARCHAR(10), v.Fecha, 103), "
                + "c.NombreCompleto, e.NombreCompleto, v.Total FROM Ventas v "
                + "INNER JOIN Clientes c ON c.IdCliente = v.IdCliente "
                + "INNER JOIN Empleados e ON e.IdEmpleado = v.IdEmpleado ORDER BY v.IdVenta");
    }

    /**
     * Registra una venta completa en una sola transacción.
     * items = lista de {códigoProducto, cantidad}. El trigger de SQL Server descuenta las existencias;
     * si no alcanzan, todo se cancela. Devuelve el número de venta.
     */
    public static int registrarVenta(String codigoCliente, List<String[]> items) throws SQLException {
        try (Connection c = Conexion.obtener()) {
            c.setAutoCommit(false);
            try {
                int idVenta;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Ventas (IdCliente, IdEmpleado) VALUES ((SELECT IdCliente FROM Clientes WHERE Codigo = ?), ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, codigoCliente);
                    ps.setInt(2, Sesion.idEmpleado);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idVenta = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO DetalleVenta (IdVenta, IdProducto, Cantidad, PrecioUnitario) "
                        + "SELECT ?, IdProducto, ?, Precio FROM Productos WHERE Codigo = ?")) {
                    for (String[] item : items) {
                        ps.setInt(1, idVenta);
                        ps.setInt(2, Integer.parseInt(item[1]));
                        ps.setString(3, item[0]);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Ventas SET Total = (SELECT SUM(Subtotal) FROM DetalleVenta WHERE IdVenta = ?) WHERE IdVenta = ?")) {
                    ps.setInt(1, idVenta);
                    ps.setInt(2, idVenta);
                    ps.executeUpdate();
                }
                c.commit();
                return idVenta;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Anula una venta: borra su detalle (el trigger devuelve las existencias) y la venta. */
    public static void anularVenta(int idVenta) throws SQLException {
        try (Connection c = Conexion.obtener()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM DetalleVenta WHERE IdVenta = ?")) {
                    ps.setInt(1, idVenta);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM Ventas WHERE IdVenta = ?")) {
                    ps.setInt(1, idVenta);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Texto con el detalle de una venta, para mostrarlo en un mensaje. */
    public static String detalleVenta(int idVenta, double total) throws SQLException {
        DefaultTableModel m = Estilo.modelo(new String[]{"Producto", "Cantidad", "Subtotal"}, new Object[0][]);
        cargar(m, "SELECT p.Nombre, d.Cantidad, d.Subtotal FROM DetalleVenta d "
                + "INNER JOIN Productos p ON p.IdProducto = d.IdProducto WHERE d.IdVenta = ?", idVenta);
        StringBuilder sb = new StringBuilder(String.format("Venta N.º %04d\n\n", idVenta));
        for (int i = 0; i < m.getRowCount(); i++) {
            sb.append(m.getValueAt(i, 0)).append("  x").append(m.getValueAt(i, 1))
              .append("  =  L ").append(String.format("%.2f", (Double) m.getValueAt(i, 2))).append("\n");
        }
        sb.append(String.format("\nTotal: L %.2f", total));
        return sb.toString();
    }

    // ================= Consultas =================

    public static void cargarDisponibles(DefaultTableModel m) throws SQLException {
        cargar(m, "SELECT Codigo, Nombre, Categoria, Precio, Existencia FROM vw_ProductosDisponibles ORDER BY IdProducto");
    }

    public static void cargarPocasExistencias(DefaultTableModel m) throws SQLException {
        cargar(m, "SELECT Codigo, Nombre, Categoria, Existencia FROM vw_PocasExistencias ORDER BY IdProducto");
    }

    public static void cargarVentasRango(DefaultTableModel m, LocalDate desde, LocalDate hasta) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + String.format(NUMERO_VENTA, "IdVenta")
                + ", CONVERT(VARCHAR(10), Fecha, 103), Cliente, Vendedor, Total FROM vw_VentasRealizadas WHERE 1 = 1");
        List<Object> p = new ArrayList<>();
        if (desde != null) { sql.append(" AND CAST(Fecha AS DATE) >= ?"); p.add(java.sql.Date.valueOf(desde)); }
        if (hasta != null) { sql.append(" AND CAST(Fecha AS DATE) <= ?"); p.add(java.sql.Date.valueOf(hasta)); }
        sql.append(" ORDER BY IdVenta");
        cargar(m, sql.toString(), p.toArray());
    }

    public static void cargarComprasCliente(DefaultTableModel m, String codigoCliente) throws SQLException {
        cargar(m, "SELECT " + String.format(NUMERO_VENTA, "IdVenta") + ", CONVERT(VARCHAR(10), Fecha, 103), "
                + "Producto, Cantidad, Subtotal FROM vw_ComprasPorCliente WHERE CodigoCliente = ? ORDER BY IdVenta",
                codigoCliente);
    }
}
