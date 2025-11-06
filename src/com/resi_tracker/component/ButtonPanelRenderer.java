package com.resi_tracker.component;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class ButtonPanelRenderer extends JPanel implements TableCellRenderer {

    private ImageIcon iconEdit, iconDelete;
    private final JButton editButton = new JButton();
    private final JButton deleteButton = new JButton();

    private static final Color EVEN_ROW_COLOR = Color.WHITE;
    private static final Color ODD_ROW_COLOR = new Color(235, 235, 235);
    private static final Color SELECTED_COLOR = new Color(215, 215, 215);

    public ButtonPanelRenderer() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
        add(editButton);
        add(deleteButton);

        // Set tombol transparan
        editButton.setContentAreaFilled(false);
        editButton.setBorderPainted(false);
        editButton.setFocusPainted(false);
        deleteButton.setContentAreaFilled(false);
        deleteButton.setBorderPainted(false);
        deleteButton.setFocusPainted(false);

        try {
            iconEdit = new ImageIcon(getClass().getResource("/com/resi_tracker/image/edit15px.png"));
            iconDelete = new ImageIcon(getClass().getResource("/com/resi_tracker/image/delete15px.png"));
            editButton.setIcon(iconEdit);
            deleteButton.setIcon(iconDelete);
        } catch (Exception e) {
            System.err.println("Icon tidak ditemukan: " + e.getMessage());
        }
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        // Tentukan warna latar
        Color bgColor;
        if (isSelected) {
            bgColor = SELECTED_COLOR;
        } else {
            bgColor = (row % 2 == 0) ? EVEN_ROW_COLOR : ODD_ROW_COLOR;
        }

        setBackground(bgColor);
        editButton.setBackground(bgColor);
        deleteButton.setBackground(bgColor);

        return this;
    }
}
