package joyeria;

import javax.swing.table.DefaultTableModel;

/** Tablas que se muestran en pantalla. Se llenan desde SQL Server con la clase Repositorio. */
public class Datos {
    public static final DefaultTableModel productos = Estilo.modelo(
        new String[]{"Código", "Nombre", "Categoría", "Precio (L)", "Existencia"}, new Object[0][]);

    public static final DefaultTableModel clientes = Estilo.modelo(
        new String[]{"Código", "Nombre completo", "Teléfono", "Correo electrónico"}, new Object[0][]);

    public static final DefaultTableModel empleados = Estilo.modelo(
        new String[]{"Código", "Nombre", "Tipo", "Teléfono", "Usuario", "Estado"}, new Object[0][]);

    public static final DefaultTableModel ventas = Estilo.modelo(
        new String[]{"N.º venta", "Fecha", "Cliente", "Vendedor", "Total (L)"}, new Object[0][]);
}
