package joyeria;

import java.awt.Window;
import java.util.function.Predicate;

/** Ventana para ingresar o modificar un empleado (administrador o vendedor). */
public class FrmNuevoEmpleado extends BaseForm {
    public FrmNuevoEmpleado(Window dueno, String titulo, Predicate<String[]> alGuardar) {
        super(dueno, titulo,
            new String[]{"Código de empleado", "Nombre completo", "Tipo de empleado", "Teléfono",
                         "Usuario", "Contraseña", "Correo electrónico", "Estado"},
            new String[][]{null, null, {"Vendedor", "Trabajador", "Administrador"}, null, null, null, null, {"Activo", "Inactivo"}},
            alGuardar);
    }
}
