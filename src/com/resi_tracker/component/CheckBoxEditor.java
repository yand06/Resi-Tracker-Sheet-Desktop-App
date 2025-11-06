package com.resi_tracker.component;

import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class CheckBoxEditor extends AbstractCellEditor implements TableCellEditor {

    private final JCheckBox checkBox = new JCheckBox();

    public CheckBoxEditor() {
        checkBox.setHorizontalAlignment(JCheckBox.CENTER);
        checkBox.addActionListener(e -> stopCellEditing());
        checkBox.setOpaque(false);
    }

    @Override
    public Object getCellEditorValue() {
        return checkBox.isSelected();
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        checkBox.setSelected(Boolean.TRUE.equals(value));
        return checkBox;
    }
}
