package com.resi_tracker.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public class CustomHeaderRenderer extends DefaultTableCellRenderer {

    private static final Color HEADER_BG = new Color(183, 221, 249);
    private static final Color HEADER_FG = Color.BLACK;

    public CustomHeaderRenderer() {
        setHorizontalAlignment(JLabel.CENTER);
        setOpaque(true);
        setFont(new Font("SansSerif", Font.BOLD, 16));
        setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        if (value instanceof JCheckBox) {
            JCheckBox checkBox = (JCheckBox) value;
            checkBox.setBackground(HEADER_BG);
            checkBox.setHorizontalAlignment(JLabel.CENTER);
            checkBox.setBorder(new EmptyBorder(4, 4, 4, 4));
            return checkBox;
        }

        if (value != null) {
            value = value.toString().toUpperCase();
        }

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBackground(HEADER_BG);
        setForeground(HEADER_FG);

        return this;
    }
}
