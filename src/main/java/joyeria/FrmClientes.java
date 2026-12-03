package joyeria;

import java.sql.SQLException;

/** Lista de clientes con botones Nuevo, Modificar y Eliminar (guarda en SQL Server). */
public class FrmClientes extends BaseLista {
    public FrmClientes() {
        super("Administración de Clientes", Datos.clientes,
              new String[]{"Nuevo cliente", "Modificar", "Eliminar"}, "Buscar cliente:");
        cargar();
    }

    private void cargar() {
        try {
            Repositorio.cargarClientes(modelo);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    @Override protected void accion1() {
        new FrmNuevoCliente(this, "Nuevo cliente", v -> {
            try {
                Repositorio.insertarCliente(v);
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
        FrmNuevoCliente d = new FrmNuevoCliente(this, "Modificar cliente", v -> {
            try {
                Repositorio.actualizarCliente(codigo, v);
                cargar();
                return true;
            } catch (SQLException e) {
                Repositorio.mostrarError(this, e);
                return false;
            }
        });
        d.setValores(new String[]{str(f, 0), str(f, 1), str(f, 2), str(f, 3)});
        d.setVisible(true);
    }

    @Override protected void accion3() {
        int f = filaSeleccionada();
        if (f < 0 || !confirmar("¿Eliminar al cliente \"" + str(f, 1) + "\"?")) return;
        try {
            Repositorio.eliminarCliente(str(f, 0));
            cargar();
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    private String str(int fila, int col) { return modelo.getValueAt(fila, col).toString(); }
}
