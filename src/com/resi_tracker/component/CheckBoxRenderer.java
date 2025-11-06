package com.resi_tracker.component;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class CheckBoxRenderer extends JCheckBox implements TableCellRenderer {

    public CheckBoxRenderer() {
        setHorizontalAlignment(JLabel.CENTER);
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        setSelected(value != null && (Boolean) value);

        if (isSelected) {
            setBackground(new Color(215, 215, 215));
        } else {
            setBackground(row % 2 == 0 ? Color.WHITE : new Color(235, 235, 235));
        }

        return this;
    }
}
