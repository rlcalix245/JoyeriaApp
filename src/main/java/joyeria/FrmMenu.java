package joyeria;

import java.awt.*;
import javax.swing.*;

/** Menú principal: desde aquí se abre cada módulo. */
public class FrmMenu extends JFrame {
    public FrmMenu() {
        super("Menú principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Estilo.configurar(this, 520, 540);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel usuario = new JPanel(new BorderLayout());
        usuario.setOpaque(false);
        usuario.add(Estilo.etiqueta("Usuario: " + Sesion.nombre), BorderLayout.WEST);
        usuario.add(Estilo.etiqueta("Tipo: " + Sesion.tipo), BorderLayout.EAST);
        raiz.add(usuario, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(6, 1, 0, 12));
        botones.setOpaque(false);

        JButton productos = grande("Productos");
        JButton clientes = grande("Clientes");
        JButton ventas = grande("Ventas");
        JButton consultas = grande("Consultas");
        JButton empleados = grande("Empleados (solo Administrador)");
        JButton salir = Estilo.boton("Cerrar sesión", "rojo");

        productos.addActionListener(e -> new FrmProductos().setVisible(true));
        clientes.addActionListener(e -> new FrmClientes().setVisible(true));
        ventas.addActionListener(e -> new FrmVentas().setVisible(true));
        consultas.addActionListener(e -> new FrmConsultas().setVisible(true));
        empleados.addActionListener(e -> new FrmEmpleados().setVisible(true));
        salir.addActionListener(e -> {
            Sesion.nombre = "";
            Sesion.tipo = "";
            new FrmLogin().setVisible(true);
            dispose();
        });

        // Permisos según el tipo de empleado
        if (!Sesion.puedeAgregar()) {   // el vendedor solo vende
            Estilo.bloquear(productos, "Solo trabajador o administrador");
            Estilo.bloquear(clientes, "Solo trabajador o administrador");
        }
        if (!Sesion.puedeConsultar()) {
            Estilo.bloquear(consultas, "Solo el administrador");
        }
        if (!Sesion.esAdmin()) {
            Estilo.bloquear(empleados, "Solo el administrador");
        }

        botones.add(productos);
        botones.add(clientes);
        botones.add(ventas);
        botones.add(consultas);
        botones.add(empleados);
        botones.add(salir);
        raiz.add(botones, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JButton grande(String texto) {
        JButton b = Estilo.boton(texto, "normal");
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        return b;
    }
}
