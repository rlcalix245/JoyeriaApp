package joyeria;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/** Colores, fuentes y componentes con el mismo estilo en todas las ventanas. */
public class Estilo {
    public static final Color AZUL = new Color(0x1F3A5F);
    public static final Color ROJO = new Color(0x9B2C2C);
    public static final Color FONDO = new Color(0xEEF0F3);
    public static final Color GRIS = new Color(0xD9DEE6);
    public static final Color TEXTO = new Color(0x222222);
    public static final Font FUENTE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 13);

    /** tipo: "normal" (azul), "claro" (blanco con borde) o "rojo". */
    public static JButton boton(String texto, String tipo) {
        JButton b = new JButton(texto);
        b.setFont(NEGRITA);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(Math.max(110, texto.length() * 9 + 30), 36));
        if (tipo.equals("claro")) {
            b.setBackground(Color.WHITE);
            b.setForeground(AZUL);
            b.setBorder(BorderFactory.createLineBorder(AZUL));
        } else {
            b.setBackground(tipo.equals("rojo") ? ROJO : AZUL);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        }
        return b;
    }

    /** Deja un botón sin uso (gris) con un mensaje que explica por qué. */
    public static void bloquear(JButton b, String motivo) {
        b.setEnabled(false);
        b.setBackground(new Color(0xB5BCC7));
        b.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        b.setToolTipText(motivo);
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(NEGRITA);
        l.setForeground(AZUL);
        return l;
    }

    public static JTextField campo(int columnas) {
        JTextField t = new JTextField(columnas);
        t.setFont(FUENTE);
        t.setPreferredSize(new Dimension(t.getPreferredSize().width, 32));
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x8A93A0)),
                BorderFactory.createEmptyBorder(0, 6, 0, 6)));
        return t;
    }

    public static JTextField soloLectura(String texto, int columnas) {
        JTextField t = campo(columnas);
        t.setText(texto);
        t.setEditable(false);
        t.setBackground(new Color(0xF4F5F7));
        return t;
    }

    public static DefaultTableModel modelo(String[] columnas, Object[][] datos) {
        return new DefaultTableModel(datos, columnas) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        };
    }

    public static JTable tabla(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setFont(FUENTE);
        t.setRowHeight(28);
        t.setGridColor(new Color(0xD0D5DD));
        t.setSelectionBackground(new Color(0xCFE0F7));
        t.setSelectionForeground(Color.BLACK);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(NEGRITA);
        t.getTableHeader().setBackground(GRIS);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static JPanel panelBlanco() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xB5BCC7)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        return p;
    }

    public static void configurar(JFrame f, int ancho, int alto) {
        f.setSize(ancho, alto);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(FONDO);
    }
}
