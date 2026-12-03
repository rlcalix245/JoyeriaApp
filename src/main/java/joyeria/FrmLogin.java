package joyeria;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

/** Ventana de inicio de sesión. */
public class FrmLogin extends JFrame {
    private final JTextField txtUsuario = Estilo.campo(18);
    private final JPasswordField txtClave = new JPasswordField(18);

    public FrmLogin() {
        super("Inicio de sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Estilo.configurar(this, 420, 340);
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel titulo = new JLabel("Joyería y Bisutería", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Estilo.AZUL);
        raiz.add(titulo, BorderLayout.NORTH);

        JPanel panel = Estilo.panelBlanco();
        panel.setLayout(new GridLayout(4, 1, 0, 6));
        txtClave.setPreferredSize(new Dimension(200, 32));
        panel.add(Estilo.etiqueta("Usuario"));
        panel.add(txtUsuario);
        panel.add(Estilo.etiqueta("Contraseña"));
        panel.add(txtClave);
        raiz.add(panel, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        JButton salir = Estilo.boton("Salir", "rojo");
        JButton ingresar = Estilo.boton("Ingresar", "normal");
        salir.addActionListener(e -> System.exit(0));
        ingresar.addActionListener(e -> ingresar());
        txtClave.addActionListener(e -> ingresar());
        botones.add(salir);
        botones.add(ingresar);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
        getRootPane().setDefaultButton(ingresar);
    }

    private void ingresar() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        try {
            if (!Repositorio.login(usuario, clave)) {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos (o empleado inactivo).",
                        "No se pudo ingresar", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            Repositorio.mostrarError(this, ex);
            return;
        }
        new FrmMenu().setVisible(true);
        dispose();
    }
}
