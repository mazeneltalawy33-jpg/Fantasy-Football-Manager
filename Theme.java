import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

/** Colors, fonts and small helpers to make Swing look modern and dark. */
class Theme {
    static final Color BG = new Color(15, 20, 33);
    static final Color PANEL = new Color(24, 32, 50);
    static final Color CARD = new Color(32, 42, 64);
    static final Color ACCENT = new Color(46, 204, 113);
    static final Color TEXT = new Color(235, 240, 250);
    static final Color MUTED = new Color(150, 160, 180);
    static final Color DANGER = new Color(231, 76, 60);
    static final Color WARN = new Color(243, 156, 18);
    static final Color BLUE = new Color(52, 152, 219);
    static final Color PURPLE = new Color(155, 89, 182);

    static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);
    static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);

    /** Sets the look and feel and the dark colors for all Swing components. */
    static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // ignore: the default look will be used
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", BASE);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("TextField.background", CARD);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.BLACK);
        UIManager.put("ComboBox.font", BASE);
        UIManager.put("TabbedPane.contentAreaColor", BG);
        UIManager.put("TabbedPane.selected", CARD);
        UIManager.put("TabbedPane.background", PANEL);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.font", BOLD);
        UIManager.put("ScrollPane.background", BG);
    }

    /** Creates a colored button. */
    static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(BOLD);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Styles a text field. */
    static void field(JTextField f) {
        f.setFont(BASE);
        f.setBorder(new CompoundBorder(new LineBorder(new Color(60, 72, 100)), new EmptyBorder(6, 8, 6, 8)));
    }

    /** Creates a styled, read-only table with the given columns. */
    static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setFont(BASE);
        t.setRowHeight(28);
        t.setGridColor(new Color(45, 58, 85));
        t.setSelectionBackground(new Color(39, 120, 80));
        t.setSelectionForeground(Color.WHITE);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(PANEL);
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setFont(BOLD);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Puts a table inside a dark scroll pane. */
    static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(CARD);
        sp.setBorder(new LineBorder(new Color(45, 58, 85)));
        return sp;
    }

    /** Creates a table model whose cells cannot be edited. */
    static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    /** Draws text centered on a point. */
    static void centered(Graphics2D g, String s, int cx, int cy) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
    }

    /** Color of a position. */
    static Color posColor(String pos) {
        if (pos.equals("GK")) return new Color(241, 196, 15);
        if (pos.equals("DEF")) return BLUE;
        if (pos.equals("MID")) return PURPLE;
        return DANGER;
    }
}
