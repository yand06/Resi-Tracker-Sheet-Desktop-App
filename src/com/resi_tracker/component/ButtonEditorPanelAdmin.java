package com.resi_tracker.component;

import com.resi_tracker.config.DatabaseConnection;
import com.resi_tracker.sound.PlaySound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ButtonEditorPanelAdmin extends AbstractCellEditor implements TableCellEditor {

    private ImageIcon iconEdit, iconDelete;
    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
    private final JButton editButton = new JButton();
    private final JButton deleteButton = new JButton();
    private final JTable table;
    PlaySound play = new PlaySound();

    public ButtonEditorPanelAdmin(JTable table) {
        this.table = table;
        editButton.setOpaque(false);
        deleteButton.setOpaque(false);
        try {
            iconEdit = new ImageIcon(getClass().getResource("/com/resi_tracker/image/edit15px.png"));
            iconDelete = new ImageIcon(getClass().getResource("/com/resi_tracker/image/delete15px.png"));
            editButton.setIcon(iconEdit);
            deleteButton.setIcon(iconDelete);
        } catch (Exception e) {
            System.err.println("Icon tidak ditemukan: " + e.getMessage());
        }

        // Atur tombol agar terlihat bersih
        Dimension btnSize = new Dimension(33, 33);
        editButton.setPreferredSize(btnSize);
        deleteButton.setPreferredSize(btnSize);
        for (JButton btn : new JButton[]{editButton, deleteButton}) {
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
        }

        // Tambah tombol ke panel
        panel.add(editButton);
        panel.add(deleteButton);

        // Tombol Edit
        editButton.addActionListener((ActionEvent e) -> {
            stopCellEditing();
            int row = table.getSelectedRow();
            if (row >= 0) {
                Object namaAdminObj = table.getValueAt(row, 2);
                if (namaAdminObj != null) {
                    String oldNama = namaAdminObj.toString();
                    String newNama = JOptionPane.showInputDialog(table, "Edit Nama Admin:", oldNama);
                    if (newNama != null && !newNama.trim().isEmpty() && !newNama.equals(oldNama)) {
                        try (Connection conn = DatabaseConnection.getConnection()) {
                            String sql = "UPDATE admins SET nama_admin = ? WHERE nama_admin = ?";
                            PreparedStatement stmt = conn.prepareStatement(sql);
                            stmt.setString(1, newNama);
                            stmt.setString(2, oldNama);
                            int affected = stmt.executeUpdate();
                            if (affected > 0) {
                                table.setValueAt(newNama, row, 2);
                                play.playSound("/com/resi_tracker/sound/Scan.mp3");
                            } else {
                                play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(table, "Terjadi kesalahan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });

        // Tombol Hapus
        deleteButton.addActionListener((ActionEvent e) -> {
            stopCellEditing();
            int row = table.getSelectedRow();
            if (row >= 0 && row < table.getRowCount()) {
                Object namaAdminObj = table.getValueAt(row, 2);
                if (namaAdminObj != null) {
                    String namaAdmin = namaAdminObj.toString();

                    // Konfirmasi sebelum hapus
                    int confirm = JOptionPane.showConfirmDialog(
                            SwingUtilities.getWindowAncestor(table),
                            "Apakah kamu yakin mau hapus data ini?",
                            "Konfirmasi Hapus",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        try (Connection conn = DatabaseConnection.getConnection()) {
                            String sql = "DELETE FROM admins WHERE nama_admin = ?";
                            PreparedStatement stmt = conn.prepareStatement(sql);
                            stmt.setString(1, namaAdmin);
                            int affectedRows = stmt.executeUpdate();

                            if (affectedRows > 0) {
                                ((DefaultTableModel) table.getModel()).removeRow(row);
                                play.playSound("/com/resi_tracker/sound/Scan.mp3");
                                System.out.println("Berhasil hapus admin: " + namaAdmin);
                            } else {
                                play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
//                                JOptionPane.showMessageDialog(table, "Gagal menghapus admin.", "Gagal", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (SQLException ex) {
                            JOptionPane.showMessageDialog(table, "Error SQL: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                            ex.printStackTrace();
                        }
                    }
                }
            }
        });
    }

    @Override
    public Object getCellEditorValue() {
        return "";
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {

        // Buat ulang panel setiap kali komponen editor dibutuhkan
        JPanel newPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        JButton newEditButton = new JButton(iconEdit);
        JButton newDeleteButton = new JButton(iconDelete);

        Dimension btnSize = new Dimension(33, 33);
        newEditButton.setPreferredSize(btnSize);
        newDeleteButton.setPreferredSize(btnSize);

        for (JButton btn : new JButton[]{newEditButton, newDeleteButton}) {
            btn.setOpaque(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
        }

        newPanel.setOpaque(true); // Jika ingin putih
        newPanel.setBackground(Color.WHITE);
        newPanel.add(newEditButton);
        newPanel.add(newDeleteButton);

        // Action Edit
        newEditButton.addActionListener((ActionEvent e) -> {
            stopCellEditing();  // pastikan keluar dari mode edit
            Object namaAdminObj = table.getValueAt(row, 2);
            if (namaAdminObj != null) {
                String oldNama = namaAdminObj.toString();
                String newNama = JOptionPane.showInputDialog(table, "Edit Nama Admin:", oldNama);
                if (newNama != null && !newNama.trim().isEmpty() && !newNama.equals(oldNama)) {
                    try (Connection conn = DatabaseConnection.getConnection()) {
                        String sql = "UPDATE admins SET nama_admin = ? WHERE nama_admin = ?";
                        PreparedStatement stmt = conn.prepareStatement(sql);
                        stmt.setString(1, newNama);
                        stmt.setString(2, oldNama);
                        int affected = stmt.executeUpdate();
                        if (affected > 0) {
                            table.setValueAt(newNama, row, 2);
                            play.playSound("/com/resi_tracker/sound/Scan.mp3");
                        } else {
                            play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(table, "Terjadi kesalahan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        // Action Delete
        newDeleteButton.addActionListener((ActionEvent e) -> {
            stopCellEditing();  // pastikan keluar dari mode edit
            Object namaAdminObj = table.getValueAt(row, 2);
            if (namaAdminObj != null) {
                String namaAdmin = namaAdminObj.toString();
                int confirm = JOptionPane.showConfirmDialog(table,
                        "Apakah kamu yakin mau hapus data ini?",
                        "Konfirmasi Hapus",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    try (Connection conn = DatabaseConnection.getConnection()) {
                        String sql = "DELETE FROM admins WHERE nama_admin = ?";
                        PreparedStatement stmt = conn.prepareStatement(sql);
                        stmt.setString(1, namaAdmin);
                        int affectedRows = stmt.executeUpdate();
                        if (affectedRows > 0) {
                            ((DefaultTableModel) table.getModel()).removeRow(row);
                            play.playSound("/com/resi_tracker/sound/Scan.mp3");
                        } else {
                            play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(table, "Error SQL: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        return newPanel;
    }

}
