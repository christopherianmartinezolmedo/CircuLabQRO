package mx.circulab.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Paleta y componentes con la identidad visual de CircuLab QRO. */
public final class Estilo {
    public static final Color VERDE = new Color(0x1E8C5A);
    public static final Color HOJA = new Color(0x7BC043);
    public static final Color PETROLEO = new Color(0x0F4C5C);
    public static final Color AMBAR = new Color(0xF2A541);
    public static final Color ARENA = new Color(0xF5F1E8);
    public static final Color ROJO = new Color(0xC0392B);
    public static final Color GRIS = new Color(0x6B7B83);

    public static final Font TEXTO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 16);

    private Estilo() { }

    public static void aplicarGlobal() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("Panel.background", ARENA);
        UIManager.put("OptionPane.background", ARENA);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", ARENA);
        UIManager.put("TabbedPane.font", NEGRITA);
        UIManager.put("Label.font", TEXTO);
        UIManager.put("TextField.font", TEXTO);
        UIManager.put("ComboBox.font", TEXTO);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("CheckBox.background", Color.WHITE);
        UIManager.put("Table.font", TEXTO);
        UIManager.put("Button.font", NEGRITA);
    }

    public static JButton boton(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setFont(NEGRITA);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        return b;
    }

    public static JPanel tarjeta(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        TitledBorder borde = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xD9D4C7)), titulo);
        borde.setTitleFont(NEGRITA);
        borde.setTitleColor(PETROLEO);
        p.setBorder(BorderFactory.createCompoundBorder(borde, new EmptyBorder(6, 8, 6, 8)));
        return p;
    }

    public static void formatearTabla(JTable tabla) {
        tabla.setRowHeight(26);
        tabla.setFont(TEXTO);
        tabla.setGridColor(new Color(0xE4E0D6));
        tabla.setSelectionBackground(new Color(0xCDE7D8));
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setFillsViewportHeight(true);
        JTableHeader h = tabla.getTableHeader();
        h.setReorderingAllowed(false);
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setBackground(PETROLEO);
        r.setForeground(Color.WHITE);
        r.setFont(NEGRITA);
        r.setHorizontalAlignment(SwingConstants.LEFT);
        r.setBorder(new EmptyBorder(4, 6, 4, 6));
        h.setDefaultRenderer((t, valor, sel, foco, fila, col) -> {
            JLabel l = (JLabel) r.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
            l.setOpaque(true);
            return l;
        });
    }
}
