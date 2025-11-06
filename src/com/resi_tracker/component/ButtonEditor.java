package com.resi_tracker.component;

import com.resi_tracker.config.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ButtonEditor extends AbstractCellEditor implements TableCellEditor {

    String trashIcon = "\uD83D\uDDD1";
    private final JButton button = new JButton(trashIcon);
    private final JTable table;

    public ButtonEditor(JTable table) {
        this.table = table;
        button.setOpaque(false);
        button.addActionListener((ActionEvent e) -> {
            int row = table.getSelectedRow();

            if (row >= 0 && row < table.getRowCount()) {
                Object noResiObj = table.getValueAt(row, 2);
                if (noResiObj != null) {
                    String noResi = noResiObj.toString();

                    // Konfirmasi sebelum hapus
                    int confirm = JOptionPane.showConfirmDialog(
                            SwingUtilities.getWindowAncestor(table), // ini memastikan dialog muncul di tengah window utama
                            "Apakah kamu yakin mau hapus data ini?",
                            "Konfirmasi Hapus",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        try (Connection conn = DatabaseConnection.getConnection()) {
                            String sql = "DELETE FROM resi WHERE no_resi = ?";
                            PreparedStatement stmt = conn.prepareStatement(sql);
                            stmt.setString(1, noResi);
                            int affectedRows = stmt.executeUpdate();

                            if (affectedRows > 0) {
                                ((DefaultTableModel) table.getModel()).removeRow(row);
                                System.out.println("Berhasil hapus No Resi: " + noResi);
                            } else {
                                JOptionPane.showMessageDialog(table, "Data tidak ditemukan atau gagal dihapus.", "Gagal", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(table, "Terjadi kesalahan saat menghapus data.\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
                stopCellEditing(); // penting untuk menghentikan mode edit
            }
        });
    }

    @Override
    public Object getCellEditorValue() {
        return "Hapus";
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object obj, boolean isSelected, int row, int col) {
        return button;
    }
}
