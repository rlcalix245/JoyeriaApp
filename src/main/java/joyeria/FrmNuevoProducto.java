package joyeria;

import java.awt.Window;
import java.util.function.Predicate;

/** Ventana para ingresar o modificar un producto. */
public class FrmNuevoProducto extends BaseForm {
    public FrmNuevoProducto(Window dueno, String titulo, Predicate<String[]> alGuardar) {
        super(dueno, titulo,
            new String[]{"Código", "Nombre", "Categoría", "Precio (L)", "Cantidad", "Stock mínimo"},
            new String[][]{null, null, {"Collares", "Anillos", "Pulseras", "Aretes", "Cadenas", "Otros"}, null, null, null},
            alGuardar);
    }
}
