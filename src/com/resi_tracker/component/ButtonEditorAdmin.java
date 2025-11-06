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

public class ButtonEditorAdmin extends AbstractCellEditor implements TableCellEditor {

    private final JButton button = new JButton("\uD83D\uDDD1");
    private final JTable table;

    public ButtonEditorAdmin(JTable table) {
        this.table = table;

        button.addActionListener((ActionEvent e) -> {
            int row = table.getSelectedRow();

            if (row >= 0 && row < table.getRowCount()) {
                // ✅ Hentikan editing SEBELUM menghapus data
                stopCellEditing();

                // Ambil nilai nama_admin dari kolom ke-2 (index 2)
                Object namaAdminObj = table.getValueAt(row, 2);
                if (namaAdminObj != null) {
                    String namaAdmin = namaAdminObj.toString();

                    try (Connection conn = DatabaseConnection.getConnection()) {
                        String sql = "DELETE FROM admins WHERE nama_admin = ?";
                        PreparedStatement stmt = conn.prepareStatement(sql);
                        stmt.setString(1, namaAdmin);
                        int affectedRows = stmt.executeUpdate();

                        if (affectedRows > 0) {
                            ((DefaultTableModel) table.getModel()).removeRow(row);
                            System.out.println("Berhasil hapus admin: " + namaAdmin);
                        } else {
                            JOptionPane.showMessageDialog(table,
                                    "Admin tidak ditemukan atau gagal dihapus.",
                                    "Gagal", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(table,
                                "Terjadi kesalahan saat menghapus data admin.\n" + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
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
