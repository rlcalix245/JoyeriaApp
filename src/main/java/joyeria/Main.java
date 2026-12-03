package joyeria;

import javax.swing.SwingUtilities;

/** Punto de entrada: abre la ventana de inicio de sesión. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
