package joyeria;

import java.awt.Window;
import java.util.function.Predicate;

/** Ventana para ingresar o modificar un cliente. */
public class FrmNuevoCliente extends BaseForm {
    public FrmNuevoCliente(Window dueno, String titulo, Predicate<String[]> alGuardar) {
        super(dueno, titulo,
            new String[]{"Código", "Nombre completo", "Teléfono", "Correo electrónico"},
            new String[][]{null, null, null, null},
            alGuardar);
    }
}
