package com.resi_tracker.component;

import java.awt.Color;
import java.awt.Component;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;

public class ButtonRenderer extends JButton implements TableCellRenderer {

    private ImageIcon icon;
    private static final Color EVEN_ROW_COLOR = Color.WHITE;
    private static final Color ODD_ROW_COLOR = new Color(235, 235, 235);
    private static final Color SELECTED_COLOR = new Color(215, 215, 215);

    public ButtonRenderer() {
        try {
            icon = new ImageIcon(getClass().getResource("/com/resi_tracker/image/delete.png"));
            setIcon(icon);
        } catch (Exception e) {
            System.err.println("Icon tidak ditemukan: " + e.getMessage());
        }

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        setBorder(new EmptyBorder(5, 5, 5, 5));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object obj, boolean isSelected, boolean hasFocus, int row, int col) {
        if (isSelected) {
            setBackground(SELECTED_COLOR);
        } else {
            setBackground(row % 2 == 0 ? EVEN_ROW_COLOR : ODD_ROW_COLOR);
        }

        return this;
    }
}
