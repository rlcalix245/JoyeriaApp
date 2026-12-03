package joyeria;

/**
 * Guarda quién inició sesión y qué puede hacer.
 *   Vendedor      -> solo vender (productos existentes a clientes existentes).
 *   Trabajador    -> vender + ingresar productos nuevos y clientes nuevos. No modifica ni elimina.
 *   Administrador -> todo (modificar, eliminar, empleados, consultas).
 */
public class Sesion {
    public static int idEmpleado = 0;
    public static String nombre = "";
    public static String tipo = "";   // "Administrador", "Trabajador" o "Vendedor"

    public static boolean esAdmin() { return tipo.equals("Administrador"); }

    /** Ingresar productos nuevos y clientes nuevos: trabajador y administrador. */
    public static boolean puedeAgregar() { return tipo.equals("Administrador") || tipo.equals("Trabajador"); }

    /** Modificar, eliminar, anular, ver detalle: solo administrador. */
    public static boolean puedeModificar() { return esAdmin(); }

    /** Ventana de Consultas: solo administrador. */
    public static boolean puedeConsultar() { return esAdmin(); }

    /** Todos los tipos de empleado pueden vender. */
    public static boolean puedeVender() { return true; }
}
