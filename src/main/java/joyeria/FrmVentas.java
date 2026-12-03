package joyeria;

import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Lista de ventas realizadas (SQL Server). De aquí se abre la ventana de Nueva venta. */
public class FrmVentas extends BaseLista {
    public FrmVentas() {
        super("Registro de Ventas", Datos.ventas,
              new String[]{"Nueva venta", "Ver detalle", "Anular venta"}, "Buscar por cliente o fecha:");
        cargar();
    }

    private void cargar() {
        try {
            Repositorio.cargarVentas(modelo);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    @Override protected void accion1() {
        new FrmNuevaVenta(this).setVisible(true);
        cargar();   // al cerrar la ventana de venta, se actualiza la lista
    }

    @Override protected void accion2() {
        int f = filaSeleccionada();
        if (f < 0) return;
        try {
            int numero = Integer.parseInt(modelo.getValueAt(f, 0).toString());
            String texto = Repositorio.detalleVenta(numero, (Double) modelo.getValueAt(f, 4));
            JOptionPane.showMessageDialog(this, texto, "Detalle de la venta", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    @Override protected void accion3() {
        int f = filaSeleccionada();
        if (f < 0 || !confirmar("¿Anular esta venta? Los productos regresarán al inventario.")) return;
        try {
            Repositorio.anularVenta(Integer.parseInt(modelo.getValueAt(f, 0).toString()));
            cargar();
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }
}
