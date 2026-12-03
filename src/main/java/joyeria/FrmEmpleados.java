package joyeria;

import java.sql.SQLException;

/** Lista de empleados (solo para el administrador). Guarda en SQL Server. */
public class FrmEmpleados extends BaseLista {
    public FrmEmpleados() {
        super("Administración de Empleados", Datos.empleados,
              new String[]{"Nuevo empleado", "Modificar", "Desactivar"}, "Buscar empleado:");
        cargar();
    }

    private void cargar() {
        try {
            Repositorio.cargarEmpleados(modelo);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    @Override protected void accion1() {
        FrmNuevoEmpleado d = new FrmNuevoEmpleado(this, "Nuevo empleado", v -> {
            try {
                Repositorio.insertarEmpleado(v);
                cargar();
                return true;
            } catch (SQLException e) {
                Repositorio.mostrarError(this, e);
                return false;
            }
        });
        // Sugiere el siguiente código: EMP-005, EMP-006...
        d.setValores(new String[]{String.format("EMP-%03d", modelo.getRowCount() + 1)});
        d.setVisible(true);
    }

    @Override protected void accion2() {
        int f = filaSeleccionada();
        if (f < 0) return;
        String codigo = str(f, 0);
        String correo;
        try {
            correo = Repositorio.uno("SELECT Correo FROM Empleados WHERE CodigoEmpleado = ?", codigo);
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
            return;
        }
        FrmNuevoEmpleado d = new FrmNuevoEmpleado(this,
                "Modificar empleado (escriba de nuevo la contraseña)", v -> {
            try {
                Repositorio.actualizarEmpleado(codigo, v);
                cargar();
                return true;
            } catch (SQLException e) {
                Repositorio.mostrarError(this, e);
                return false;
            }
        });
        d.setValores(new String[]{str(f, 0), str(f, 1), str(f, 2), str(f, 3), str(f, 4), "", correo, str(f, 5)});
        d.setVisible(true);
    }

    @Override protected void accion3() {
        int f = filaSeleccionada();
        if (f < 0 || !confirmar("¿Desactivar al empleado \"" + str(f, 1) + "\"?")) return;
        try {
            Repositorio.desactivarEmpleado(str(f, 0));
            cargar();
        } catch (SQLException e) {
            Repositorio.mostrarError(this, e);
        }
    }

    private String str(int fila, int col) { return modelo.getValueAt(fila, col).toString(); }
}
