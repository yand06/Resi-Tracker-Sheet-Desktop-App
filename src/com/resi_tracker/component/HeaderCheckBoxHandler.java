package com.resi_tracker.component;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.text.StyleConstants;

public class HeaderCheckBoxHandler extends MouseAdapter implements TableModelListener {

    private final JCheckBox selectAllCheckBox;
    private final JTable table;
    private final int targetColumn;

    private SelectionChangeListener selectionListener;

    public HeaderCheckBoxHandler(JTable table, int columnIndex) {
        this.table = table;
        this.targetColumn = columnIndex;
        this.selectAllCheckBox = new JCheckBox();
        this.selectAllCheckBox.setHorizontalAlignment(JCheckBox.CENTER);

        table.getModel().addTableModelListener(this);

        JTableHeader header = table.getTableHeader();
        header.addMouseListener(this);

        TableColumn column = table.getColumnModel().getColumn(targetColumn);
        column.setHeaderRenderer(new CheckBoxHeaderRenderer(selectAllCheckBox, targetColumn));
    }

    public void setSelectionListener(SelectionChangeListener listener) {
        this.selectionListener = listener;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        JTableHeader header = table.getTableHeader();
        int viewColumn = header.columnAtPoint(e.getPoint());
        int modelColumn = table.convertColumnIndexToModel(viewColumn);

        if (modelColumn == table.convertColumnIndexToModel(targetColumn)) {
            boolean newState = !selectAllCheckBox.isSelected();
            selectAllCheckBox.setSelected(newState);
            header.repaint();

            for (int i = 0; i < table.getRowCount(); i++) {
                table.setValueAt(newState, i, modelColumn);
            }

            fireSelectionChanged();
        }
    }

    @Override
    public void tableChanged(TableModelEvent e) {
        int modelColumn = table.convertColumnIndexToModel(targetColumn);

        if (e.getType() == TableModelEvent.UPDATE
                && (e.getColumn() == modelColumn || e.getColumn() == TableModelEvent.ALL_COLUMNS)) {

            boolean allChecked = true;
            for (int i = 0; i < table.getRowCount(); i++) {
                Object value = table.getValueAt(i, modelColumn);
                if (!(Boolean.TRUE.equals(value))) {
                    allChecked = false;
                    break;
                }
            }
            selectAllCheckBox.setSelected(allChecked);
            table.getTableHeader().repaint();

            fireSelectionChanged();
        }
    }

    private void fireSelectionChanged() {
        if (selectionListener != null) {
            int modelColumn = table.convertColumnIndexToModel(targetColumn);
            boolean allSelected = true;
            boolean noneSelected = true;

            for (int i = 0; i < table.getRowCount(); i++) {
                Object val = table.getValueAt(i, modelColumn);
                if (Boolean.TRUE.equals(val)) {
                    noneSelected = false;
                } else {
                    allSelected = false;
                }
            }
            selectionListener.onSelectionChanged(allSelected, noneSelected);
        }
    }

    private static class CheckBoxHeaderRenderer extends JCheckBox implements TableCellRenderer {

        private final int targetColumn;
        private static final Color HEADER_BG = new Color(183, 221, 249); // Sesuai header lain

        public CheckBoxHeaderRenderer(JCheckBox checkBox, int targetColumn) {
            super();
            this.targetColumn = targetColumn;
            this.setModel(checkBox.getModel());
            this.setHorizontalAlignment(JCheckBox.CENTER);
            this.setOpaque(true);
            this.setBackground(HEADER_BG); // warna seragam
            this.setBorderPainted(false);
            this.setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            // Gunakan warna yang sama tanpa pengecualian
            this.setBackground(HEADER_BG);
            return this;
        }
    }

    public interface SelectionChangeListener {

        void onSelectionChanged(boolean allSelected, boolean noneSelected);
    }
}
