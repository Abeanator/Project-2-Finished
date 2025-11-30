package gui.swing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class HotelTheme {
	public static void applyGlobalTheme() {
	    // TabbedPane
	    UIManager.put("TabbedPane.selected", NAVY_BG);
	    UIManager.put("TabbedPane.contentAreaColor", NAVY_BG);
	    UIManager.put("TabbedPane.unselectedBackground", NAVY_DARK);
	    UIManager.put("TabbedPane.selectedForeground", GOLD);
	    UIManager.put("TabbedPane.unselectedForeground", TEXT_PRIMARY);

	    // Table
	    UIManager.put("Table.background", NAVY_DARK);
	    UIManager.put("Table.foreground", TEXT_PRIMARY);
	    UIManager.put("Table.gridColor", new Color(40, 60, 100));
	    UIManager.put("Table.selectionBackground", new Color(30, 50, 90));
	    UIManager.put("Table.selectionForeground", SOFT_YELLOW);
	    UIManager.put("Table.alternateRowColor", NAVY_DARK); // kills Nimbus zebra/alpha

	    // TableHeader
	    UIManager.put("TableHeader.background", NAVY_DARK);
	    UIManager.put("TableHeader.foreground", GOLD);
	    UIManager.put("TableHeader.cellBorder", BorderFactory.createMatteBorder(0,0,1,0,GOLD));

	    // ScrollPane / Viewport
	    UIManager.put("ScrollPane.background", NAVY_DARK);
	    UIManager.put("Viewport.background", NAVY_DARK);

	    // General panels/labels
	    UIManager.put("Panel.background", NAVY_BG);
	    UIManager.put("Label.foreground", TEXT_PRIMARY);
	    UIManager.put("ComboBox.background", NAVY_DARK);
	    UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
	}


    // Core colors
    public static final Color NAVY_BG      = new Color(10, 20, 45);      // main background
    public static final Color NAVY_DARK    = new Color(6, 12, 30);       // darker panels
    public static final Color GOLD         = new Color(212, 175, 55);    // luxury gold
    public static final Color SOFT_YELLOW  = new Color(245, 215, 110);   // accent
    public static final Color TEXT_PRIMARY = new Color(230, 230, 240);   // light text
    public static final Color TEXT_MUTED   = new Color(180, 180, 200);   // secondary text

    public static void styleMainFrame(JFrame frame) {
        frame.getContentPane().setBackground(NAVY_BG);
    }

    public static void styleTabbedPane(JTabbedPane tabs) {
        UIManager.put("TabbedPane.selected", NAVY_BG);
        UIManager.put("TabbedPane.contentAreaColor", NAVY_BG);
        UIManager.put("TabbedPane.unselectedBackground", NAVY_DARK);
        UIManager.put("TabbedPane.selectedForeground", GOLD);
        UIManager.put("TabbedPane.unselectedForeground", TEXT_PRIMARY);

        tabs.setOpaque(true);
        tabs.setBackground(NAVY_DARK);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setBorder(BorderFactory.createMatteBorder(0,0,1,0,GOLD));
    }

    public static void styleToolbar(JToolBar toolbar) {
        toolbar.setFloatable(false);
        toolbar.setOpaque(true);
        toolbar.setBackground(NAVY_DARK);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GOLD));
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        stylePrimaryButton(b);
        return b;
    }

    public static void stylePrimaryButton(AbstractButton b) {
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBackground(GOLD);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
    }

    public static void styleSecondaryButton(AbstractButton b) {
        b.setOpaque(true);
        b.setBackground(NAVY_DARK);
        b.setForeground(SOFT_YELLOW);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(GOLD));
    }

    public static void stylePanel(JComponent c) {
        c.setOpaque(true);
        c.setBackground(NAVY_BG);
        c.setForeground(TEXT_PRIMARY);
    }

    public static void styleDarkPanel(JComponent c) {
        c.setOpaque(true);
        c.setBackground(NAVY_DARK);
        c.setForeground(TEXT_PRIMARY);
    }

    public static void styleLabel(JLabel label) {
        label.setForeground(TEXT_PRIMARY);
    }

    public static void styleMutedLabel(JLabel label) {
        label.setForeground(TEXT_MUTED);
    }

    public static void styleTextArea(JTextArea area) {
        area.setOpaque(true);
        area.setBackground(NAVY_DARK);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(SOFT_YELLOW);
        area.setBorder(new EmptyBorder(6, 6, 6, 6));
    }

    public static void styleList(JList<?> list) {
        list.setOpaque(true);
        list.setBackground(NAVY_DARK);
        list.setForeground(TEXT_PRIMARY);
        list.setSelectionBackground(new Color(30, 50, 90));
        list.setSelectionForeground(SOFT_YELLOW);
    }

    // ✅ SAFE: only styles JTable itself (no parent walking)
    public static void styleTable(JTable table) {
        table.setOpaque(true);
        table.setFillsViewportHeight(true);
        table.setBackground(NAVY_DARK);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(40, 60, 100));
        table.setRowHeight(22);

        table.setSelectionBackground(new Color(30, 50, 90));
        table.setSelectionForeground(SOFT_YELLOW);

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(NAVY_DARK);
        header.setForeground(GOLD);
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, (tbl, value, isSelected, hasFocus, row, col) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setFont(tbl.getFont());

            if (isSelected) {
                lbl.setBackground(tbl.getSelectionBackground());
                lbl.setForeground(tbl.getSelectionForeground());
            } else {
                lbl.setBackground(NAVY_DARK);
                lbl.setForeground(TEXT_PRIMARY);
            }
            return lbl;
        });
    }

    // ✅ NEW: style scroll panes separately (prevents NPE + removes translucency)
    public static void styleScrollPane(JScrollPane sp) {
        sp.setOpaque(true);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(NAVY_DARK);
        sp.setBackground(NAVY_DARK);
        sp.setBorder(null);
    }
}
