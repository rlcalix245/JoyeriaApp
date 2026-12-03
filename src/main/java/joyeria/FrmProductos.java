package joyeria;

import java.sql.SQLException;

/** Lista de productos con botones Nuevo, Modificar y Eliminar (guarda en SQL Server). */
public class FrmProductos extends BaseLista {
    public FrmProductos() {
        super("Administración de Productos", Datos.productos,
              new String[]{"Nuevo producto", "Modificar", "Eliminar"}, "Buscar producto:");
        cargar();
    }

    private void cargar() {
        try {
            Repositorio.cargarProductos(modelo);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    /** Revisa que precio, cantidad y stock mínimo sean números válidos. */
    private boolean numerosValidos(String[] v) {
        try {
            if (Double.parseDouble(v[3]) < 0 || Integer.parseInt(v[4]) < 0 || Integer.parseInt(v[5]) < 0) {
                throw new NumberFormatException();
            }
            return true;
        } catch (NumberFormatException e) {
            error("Precio, cantidad y stock mínimo deben ser números positivos.");
            return false;
        }
    }

    @Override protected void accion1() {
        new FrmNuevoProducto(this, "Nuevo producto", v -> {
            if (!numerosValidos(v)) return false;
            try {
                Repositorio.insertarProducto(v);
                cargar();
                return true;
            } catch (SQLException e) {
                Repositorio.mostrarError(this, e);
                return false;
            }
        }).setVisible(true);
    }

    @Override protected void accion2() {
        int f = filaSeleccionada();
        if (f < 0) return;
        String codigo = str(f, 0);
        String stock;
        try {
            stock = Repositorio.uno("SELECT StockMinimo FROM Productos WHERE Codigo = ?", codigo);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
            return;
        }
        FrmNuevoProducto d = new FrmNuevoProducto(this, "Modificar producto", v -> {
            if (!numerosValidos(v)) return false;
            try {
                Repositorio.actualizarProducto(codigo, v);
                cargar();
                return true;
            } catch (SQLException e) {
                Repositorio.mostrarError(this, e);
                return false;
            }
        });
        d.setValores(new String[]{str(f, 0), str(f, 1), str(f, 2), str(f, 3), str(f, 4), stock});
        d.setVisible(true);
    }

    @Override protected void accion3() {
        int f = filaSeleccionada();
        if (f < 0 || !confirmar("¿Eliminar el producto \"" + str(f, 1) + "\"?")) return;
        try {
            Repositorio.eliminarProducto(str(f, 0));
            cargar();
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    private String str(int fila, int col) { return modelo.getValueAt(fila, col).toString(); }
}
