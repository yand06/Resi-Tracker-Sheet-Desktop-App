package com.resi_tracker.view;

import com.resi_tracker.component.Button;
import com.resi_tracker.component.CustomCellRenderer;
import com.resi_tracker.component.CustomHeaderRenderer;
import com.resi_tracker.component.ButtonEditor;
import com.resi_tracker.component.ButtonRenderer;
import com.resi_tracker.component.CheckBoxEditor;
import com.resi_tracker.component.CheckBoxRenderer;
import com.resi_tracker.component.HeaderCheckBoxHandler;
import com.resi_tracker.component.ModernJSpinner;
import com.resi_tracker.component.NoBorder;
import com.resi_tracker.config.DatabaseConnection;
import com.resi_tracker.dao.DataAdmin;
import com.resi_tracker.dao.ResiDAO;
import com.resi_tracker.model.Resi;
import com.resi_tracker.notification.Notification;
import com.resi_tracker.sound.PlaySound;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.HeadlessException;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SpinnerModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

public class Packing extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private int rowsPerPage = 10;
    private int currentPage = 1;
    private int totalPages;
    int totalData = 0;
    private String idAdmin;
    PlaySound play;
    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    private String pengirimanKeTerakhir = "";
    String noResi = "";

    public Packing() {
        initComponents();
        updateTableData();
        play = new PlaySound();
        spinnerShowEntries.setValue(rowsPerPage); // Set nilai awal 10
        spinnerShowEntries.addChangeListener(e -> {
            Object value = spinnerShowEntries.getValue();
            if (value instanceof Integer) {
                int newVal = (Integer) value;
                if (newVal <= 0) {
                    newVal = 10; // default jika user isi 0 atau negatif
                    spinnerShowEntries.setValue(newVal);
                }
                rowsPerPage = newVal;
                currentPage = 1; // reset ke halaman pertama
                updateTableData();
            }
        });
        cbbPengirimanKe.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                pengirimanKeTerakhir = e.getItem().toString();
                System.out.println("=== Debug Packing Pengiriman ke : ===");
                System.out.println("Pengiriman Terakhir : " + pengirimanKeTerakhir);
                System.out.println("  === Debug Packing Pengiriman ===");
            }
        });
        DataAdmin.loadDataAdmin(cbbScannedBy);
        cbbScannedBy.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) e.getItem();
                loadIdAdmin();
                System.out.println("Admin terpilih (Packing):  " + selected);
            }
        });
        txNoResi.addActionListener((java.awt.event.ActionEvent evt) -> {
            tambahResiBaru();
        });
        txCari.setTypingSearchListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                cariNomorResi(txCari.getSearchText());
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                cariNomorResi(txCari.getSearchText());
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                // Tidak diperlukan untuk JTextField biasa
            }
        });
        cbbEditProses.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = e.getItem().toString();
                if (!selected.equalsIgnoreCase("Edit Proses")) {
                    if (!noResi.isEmpty()) {
                        if (selected.equalsIgnoreCase("Cancel")) {
                            try {
//                                resi.updateResiStatus(noResi, selected);
                                ResiDAO.cancelSeluruhDataTerpilih(tabellPacking, selected);
                                play.playSound("/com/resi_tracker/sound/Scan.mp3");
                                txNoResi.setText("");
                                updateTableData();
                            } catch (Exception ex) {
                                txNoResi.setText("");
                                play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
                                ex.printStackTrace();
                            }
                        } else if (selected.equalsIgnoreCase("Delete")) {
                            try {
                                int confirm = JOptionPane.showConfirmDialog(
                                        SwingUtilities.getWindowAncestor(tabellPacking),
                                        "Apakah kamu yakin mau hapus data ini?",
                                        "Konfirmasi Hapus",
                                        JOptionPane.YES_NO_OPTION,
                                        JOptionPane.WARNING_MESSAGE
                                );
                                if (confirm == JOptionPane.YES_OPTION) {
                                    ResiDAO.hapusSeluruhDataTerpilih(tabellPacking);
                                    play.playSound("/com/resi_tracker/sound/Scan.mp3");
                                    txNoResi.setText("");
                                    updateTableData();
                                } else {
                                    txNoResi.setText("");
                                }
                            } catch (HeadlessException ex) {
                                txNoResi.setText("");
                                play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
                                ex.printStackTrace();
                            }
                        }
                    }
                }
            }
        });
        clear();
    }

    public void clear() {
        txNoResi.setText("");
        cbbPengirimanKe.setSelectedIndex(0);
        cbbScannedBy.setSelectedIndex(0);
        cbbEditProses.setSelectedIndex(0);
        clearAllSelection();
    }

    public void updateTableData() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{
            false, "No", "Nomor Resi", "Pengiriman ke", "Scan at", "Scanned by", "Action"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 6;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class;
                }
                return super.getColumnClass(columnIndex);
            }
        };

        int start = (currentPage - 1) * rowsPerPage;

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Hitung total data
            String countSql = "SELECT COUNT(*) FROM resi WHERE status = 'packing'";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            ResultSet countRs = countStmt.executeQuery();
            totalData = 0;
            if (countRs.next()) {
                totalData = countRs.getInt(1);
            }

            totalPages = (int) Math.ceil((double) totalData / rowsPerPage);

            // Ambil data sesuai halaman saat ini
            String sql = "SELECT r.no_resi, r.pengiriman, r.created_at, a.nama_admin "
                    + "FROM resi r "
                    + "JOIN admins a ON r.admin_id = a.id "
                    + "WHERE r.status = 'packing' "
                    + "ORDER BY r.created_at DESC "
                    + "LIMIT ? OFFSET ?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, rowsPerPage);
            stmt.setInt(2, start);
            ResultSet rs = stmt.executeQuery();
            int no = start + 1;
            while (rs.next()) {
                Object[] row = new Object[]{
                    false,
                    no++,
                    rs.getString("no_resi"),
                    rs.getString("pengiriman"),
                    formatter.format(rs.getTimestamp("created_at")),
                    rs.getString("nama_admin"),
                    "..." // tombol aksi
                };
                model.addRow(row);
            }

            tabellPacking.setModel(model);
            setupTable();

            int end = Math.min(start + rowsPerPage, totalData);
            labelInfo.setText("Showing " + (start + 1) + " to " + end + " of " + totalData + " Entries");

        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Gagal memuat data dari database.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        buildPaginationButtons();
    }

    private void setupTable() {
        tabellPacking.getTableHeader().setReorderingAllowed(false);
        tabellPacking.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabellPacking.getTableHeader().setPreferredSize(new java.awt.Dimension(100, 35));
        tabellPacking.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabellPacking.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer());
        tabellPacking.getColumnModel().getColumn(0).setCellEditor(new CheckBoxEditor());
        tabellPacking.getColumnModel().getColumn(0).setMinWidth(50);
        tabellPacking.getColumnModel().getColumn(0).setMaxWidth(50);
        tabellPacking.getColumnModel().getColumn(1).setMinWidth(50);
        tabellPacking.getColumnModel().getColumn(1).setMaxWidth(50);
        tabellPacking.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        tabellPacking.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(tabellPacking));
        tabellPacking.getColumnModel().getColumn(6).setMinWidth(70);
        tabellPacking.getColumnModel().getColumn(6).setMaxWidth(70);

        HeaderCheckBoxHandler handler = new HeaderCheckBoxHandler(tabellPacking, 0);
        handler.setSelectionListener((allSelected, noneSelected) -> {
            // Callback logic
        });
        NoBorder.noBorder(jScrollPane1, tabellPacking);
    }

    private void hapusSeluruhDataTerpilih() {
        int modelCol = tabellPacking.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = tabellPacking.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) tabellPacking.getModel();

        List<String> resiTerhapus = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = tabellPacking.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) tabellPacking.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = tabellPacking.getValueAt(i, resiCol);
                if (noResiObj != null) {
                    resiTerhapus.add(noResiObj.toString());
                }
            }
        }

        // Hapus dari database
        if (!resiTerhapus.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "DELETE FROM resi WHERE no_resi = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);

                for (String noResi : resiTerhapus) {
                    stmt.setString(1, noResi);
                    stmt.executeUpdate();
                }

                // Hapus dari model tabel setelah sukses delete DB
                for (int i = tabellPacking.getRowCount() - 1; i >= 0; i--) {
                    Boolean selected = (Boolean) tabellPacking.getValueAt(i, modelCol);
                    if (Boolean.TRUE.equals(selected)) {
                        model.removeRow(i);
                    }
                }

                System.out.println("Berhasil menghapus " + resiTerhapus.size() + " data.");

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void clearAllSelection() {
        int modelCol = tabellPacking.convertColumnIndexToModel(0);
        for (int i = 0; i < tabellPacking.getRowCount(); i++) {
            tabellPacking.setValueAt(false, i, modelCol);
        }
    }

    private void buildPaginationButtons() {
        int maxButtons = 5; // tetap 5 tombol
        totalPages = (int) Math.ceil((double) totalData / rowsPerPage);

        btnPrevious.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);

        for (ActionListener a : btnPrevious.getActionListeners()) {
            btnPrevious.removeActionListener(a);
        }
        btnPrevious.addActionListener(e -> {
            currentPage--;
            updateTableData();
        });

        for (ActionListener a : btnNext.getActionListeners()) {
            btnNext.removeActionListener(a);
        }
        btnNext.addActionListener(e -> {
            currentPage++;
            updateTableData();
        });

        // Hitung index grup halaman saat ini
        int pageGroup = (currentPage - 1) / maxButtons;
        int startPage = pageGroup * maxButtons + 1;
        int endPage = Math.min(startPage + maxButtons - 1, totalPages);

        // Reset semua tombol
        com.resi_tracker.component.Button[] buttons = {hal1, hal2, hal3, hal4, hal5};
        for (Button button : buttons) {
            button.setVisible(false);
            resetPageButton(button);
        }
        halSelanjutnya.setVisible(false);
        halMax.setVisible(false);

        // Atur tombol aktif 1–5 (sliding window)
        int btnIndex = 0;
        for (int i = startPage; i <= endPage; i++) {
            if (btnIndex < buttons.length) {
                com.resi_tracker.component.Button btn = buttons[btnIndex];
                btn.setVisible(true);
                btn.setText(String.valueOf(i));

                if (i == currentPage) {
                    btn.setBackground(new Color(0, 153, 0));
                    btn.setForeground(Color.WHITE);
                } else {
                    btn.setBackground(new Color(204, 204, 204));
                    btn.setForeground(new Color(51, 51, 51));
                }

                for (ActionListener a : btn.getActionListeners()) {
                    btn.removeActionListener(a);
                }
                final int page = i;
                btn.addActionListener(e -> {
                    currentPage = page;
                    updateTableData();
                });

                btnIndex++;
            }
        }

        // Tampilkan tombol akhir jika masih banyak halaman
        if (endPage < totalPages) {
            halSelanjutnya.setVisible(true);
            halSelanjutnya.setEnabled(false);
            halMax.setVisible(true);
            halMax.setText(String.valueOf(totalPages));

            for (ActionListener a : halMax.getActionListeners()) {
                halMax.removeActionListener(a);
            }
            halMax.addActionListener(e -> {
                currentPage = totalPages;
                updateTableData();
            });
        }
    }

    private void resetPageButton(com.resi_tracker.component.Button button) {
        button.setText("");
        button.setBackground(new Color(204, 204, 204));
        button.setForeground(new Color(51, 51, 51));
        for (ActionListener a : button.getActionListeners()) {
            button.removeActionListener(a);
        }
    }

    private void tambahResiBaru() {
        ResiDAO resiDAO = new ResiDAO();
        Resi resi = new Resi();
        String input = txNoResi.getText().trim();
        String pengiriman = cbbPengirimanKe.getSelectedItem().toString();
        String scannedBy = cbbScannedBy.getSelectedItem().toString();

        if (scannedBy == null || scannedBy.trim().isEmpty()) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            txNoResi.setText("");
            return;
        }

        if (input == null || input.trim().isEmpty()) {
            return;
        }

        int id = 0;
        if (idAdmin != null) {
            id = Integer.parseInt(idAdmin);
        }

        // Cek duplikasi resi
        if (resiDAO.isResiExistsPacking(input)) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    input + " Sudah pernah di scan!", false);
            notif.setBackground(new Color(250, 218, 219));
            JLabel newLabel = notif.getLbMessageText();
            newLabel.setForeground(new Color(233, 55, 62));
            notif.showNotification();
            txNoResi.setText("");
            return;
        }

        // Set data
        if (input != null || !input.trim().isEmpty()
                || pengiriman != null || !pengiriman.trim().isEmpty()) {
            resi.setNoResi(input);
            resi.setPengiriman(pengiriman);
            resi.setStatus("Packing");
            resi.setAdminId(id);
            resi.setTanggal(LocalDate.now());

            // Simpan ke DB
            boolean success = resiDAO.insertResi(resi);
            if (success) {
                play.playSound("/com/resi_tracker/sound/Scan.mp3");
                txNoResi.setText("");
                updateTableData();
            } else {
                txNoResi.setText("");
            }
        }
    }

    private void loadIdAdmin() {
        String namaAdmin = cbbScannedBy.getSelectedItem().toString();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT id FROM admins WHERE nama_admin = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, namaAdmin);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                idAdmin = rs.getString("id");
                System.out.println("Found ID Admin: " + idAdmin + " Nama Admin: " + namaAdmin);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cariNomorResi(String query) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{
            false, "No", "Nomor Resi", "Pengiriman ke", "Scan at", "Scanned by", "Action"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 6;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : super.getColumnClass(columnIndex);
            }
        };

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT r.no_resi, r.pengiriman, r.created_at, a.nama_admin "
                    + "FROM resi r JOIN admins a ON r.admin_id = a.id "
                    + "WHERE r.no_resi LIKE ? AND status = 'packing' ORDER BY r.created_at DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + query + "%");

            ResultSet rs = stmt.executeQuery();
            int no = 1;
            while (rs.next()) {
                Object[] row = new Object[]{
                    false,
                    no++,
                    rs.getString("no_resi"),
                    rs.getString("pengiriman"),
                    formatter.format(rs.getTimestamp("created_at")),
                    rs.getString("nama_admin"),
                    "..." // tombol aksi
                };
                model.addRow(row);
            }

            tabellPacking.setModel(model);
            setupTable();
            buildPaginationButtons();

            labelInfo.setText("Menampilkan hasil pencarian untuk: " + query);
        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void checkTable() {
        int selectedRow = tabellPacking.getSelectedRow();
        if (selectedRow == -1) {
            cbbEditProses.removeAllItems();
            cbbEditProses.addItem("Edit Proses");
        } else {
            cbbEditProses.removeAllItems();
            cbbEditProses.addItem("Edit Proses");
            cbbEditProses.addItem("Cancel");
            cbbEditProses.addItem("Delete");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        labelHeader = new javax.swing.JLabel();
        panel1 = new com.resi_tracker.component.Panel();
        txNoResi = new com.resi_tracker.component.TextField_();
        jLabel2 = new javax.swing.JLabel();
        cbbPengirimanKe = new com.resi_tracker.component.ComboBoxCustom();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cbbScannedBy = new com.resi_tracker.component.ComboBoxCustom();
        cbbEditProses = new com.resi_tracker.component.ComboBoxCustom();
        jLabel5 = new javax.swing.JLabel();
        spinnerShowEntries = new ModernJSpinner();
        jLabel6 = new javax.swing.JLabel();
        panelTable = new com.resi_tracker.component.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabellPacking = new javax.swing.JTable();
        labelInfo = new javax.swing.JLabel();
        btnPrevious = new com.resi_tracker.component.Button();
        btnNext = new com.resi_tracker.component.Button();
        hal1 = new com.resi_tracker.component.Button();
        hal2 = new com.resi_tracker.component.Button();
        hal3 = new com.resi_tracker.component.Button();
        hal4 = new com.resi_tracker.component.Button();
        hal5 = new com.resi_tracker.component.Button();
        halSelanjutnya = new com.resi_tracker.component.Button();
        halMax = new com.resi_tracker.component.Button();
        txCari = new com.resi_tracker.component.SearchTextField();

        setBackground(new java.awt.Color(219, 219, 219));
        setForeground(new java.awt.Color(204, 204, 204));
        setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        setPreferredSize(new java.awt.Dimension(1095, 770));

        labelHeader.setFont(new java.awt.Font("SansSerif", 1, 30)); // NOI18N
        labelHeader.setForeground(new java.awt.Color(51, 51, 51));
        labelHeader.setText("Packing");

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomLeft(20);
        panel1.setRoundBottomRight(20);
        panel1.setRoundTopLeft(20);
        panel1.setRoundTopRight(20);

        txNoResi.setBackground(new java.awt.Color(219, 219, 219));

        jLabel2.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Input no resi");

        cbbPengirimanKe.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbPengirimanKe.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "        ", "Satu", "Dua", "Tiga", "Empat" }));
        cbbPengirimanKe.setToolTipText("");
        cbbPengirimanKe.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        jLabel3.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("Pengiriman ke");

        jLabel4.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Scanned by");

        cbbScannedBy.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbScannedBy.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "             ", "Rohman", "Muhsinin" }));
        cbbScannedBy.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2)
                    .addComponent(txNoResi, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbbPengirimanKe, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(30, 30, 30)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbbScannedBy, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(25, 25, 25))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbbPengirimanKe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbbScannedBy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txNoResi, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24))
        );

        cbbEditProses.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbEditProses.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Edit Proses" }));
        cbbEditProses.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        jLabel5.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 51, 51));
        jLabel5.setText("Show");

        spinnerShowEntries.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N

        jLabel6.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(51, 51, 51));
        jLabel6.setText("Entries");

        panelTable.setBackground(new java.awt.Color(255, 255, 255));
        panelTable.setRoundBottomLeft(20);
        panelTable.setRoundBottomRight(20);
        panelTable.setRoundTopLeft(20);
        panelTable.setRoundTopRight(20);

        tabellPacking.setBackground(new java.awt.Color(204, 204, 204));
        tabellPacking.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabellPacking.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "cbb", "No", "No Resi", "Pengiriman ke", "Scan at", "Scanned by", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabellPacking.setRowHeight(35);
        tabellPacking.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabellPackingMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabellPacking);
        if (tabellPacking.getColumnModel().getColumnCount() > 0) {
            tabellPacking.getColumnModel().getColumn(0).setMinWidth(50);
            tabellPacking.getColumnModel().getColumn(0).setMaxWidth(50);
            tabellPacking.getColumnModel().getColumn(1).setMinWidth(50);
            tabellPacking.getColumnModel().getColumn(1).setMaxWidth(50);
            tabellPacking.getColumnModel().getColumn(6).setMinWidth(70);
            tabellPacking.getColumnModel().getColumn(6).setMaxWidth(70);
        }

        javax.swing.GroupLayout panelTableLayout = new javax.swing.GroupLayout(panelTable);
        panelTable.setLayout(panelTableLayout);
        panelTableLayout.setHorizontalGroup(
            panelTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTableLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1)
                .addGap(15, 15, 15))
        );
        panelTableLayout.setVerticalGroup(
            panelTableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTableLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 399, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        labelInfo.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        labelInfo.setForeground(new java.awt.Color(51, 51, 51));

        btnPrevious.setBackground(new java.awt.Color(204, 204, 204));
        btnPrevious.setForeground(new java.awt.Color(51, 51, 51));
        btnPrevious.setText("Previous");
        btnPrevious.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        btnNext.setBackground(new java.awt.Color(204, 204, 204));
        btnNext.setForeground(new java.awt.Color(51, 51, 51));
        btnNext.setText("Next");
        btnNext.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal1.setBackground(new java.awt.Color(204, 204, 204));
        hal1.setForeground(new java.awt.Color(51, 51, 51));
        hal1.setText("1");
        hal1.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal2.setBackground(new java.awt.Color(204, 204, 204));
        hal2.setForeground(new java.awt.Color(51, 51, 51));
        hal2.setText("2");
        hal2.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal3.setBackground(new java.awt.Color(204, 204, 204));
        hal3.setForeground(new java.awt.Color(51, 51, 51));
        hal3.setText("3");
        hal3.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal4.setBackground(new java.awt.Color(204, 204, 204));
        hal4.setForeground(new java.awt.Color(51, 51, 51));
        hal4.setText("4");
        hal4.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal5.setBackground(new java.awt.Color(204, 204, 204));
        hal5.setForeground(new java.awt.Color(51, 51, 51));
        hal5.setText("5");
        hal5.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        halSelanjutnya.setBackground(new java.awt.Color(204, 204, 204));
        halSelanjutnya.setForeground(new java.awt.Color(51, 51, 51));
        halSelanjutnya.setText("...");
        halSelanjutnya.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        halMax.setBackground(new java.awt.Color(204, 204, 204));
        halMax.setForeground(new java.awt.Color(51, 51, 51));
        halMax.setText("24");
        halMax.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        txCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txCariKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel6)
                        .addGap(100, 100, 100)
                        .addComponent(cbbEditProses, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 263, Short.MAX_VALUE)
                        .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(labelHeader)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(labelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(126, 126, 126)
                        .addComponent(btnPrevious, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(hal1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(hal2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(hal3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(hal4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(hal5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(halSelanjutnya, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(halMax, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(50, 50, 50))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(labelHeader)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cbbEditProses, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPrevious, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(hal1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(hal2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(hal3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(hal4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(hal5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(halSelanjutnya, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(halMax, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(btnNext, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(50, 50, 50))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txCariKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txCariKeyTyped

    }//GEN-LAST:event_txCariKeyTyped

    private void tabellPackingMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabellPackingMouseClicked
        int selectedRow = tabellPacking.getSelectedRow();
        int selectedCol = tabellPacking.getSelectedColumn();
        checkTable();
        if (selectedRow >= 0) {
            if (selectedCol != 0) {
                Boolean isChecked = (Boolean) tabellPacking.getValueAt(selectedRow, 0);
                tabellPacking.setValueAt(!Boolean.TRUE.equals(isChecked), selectedRow, 0);
            }

            noResi = tabellPacking.getValueAt(selectedRow, 2).toString();
            String pengiriman = tabellPacking.getValueAt(selectedRow, 3).toString();
            String namaAdmin = tabellPacking.getValueAt(selectedRow, 5).toString();
            // Set nilai ke komponen input
//            txNoResi.setText(noResi);
            // Set combo box Pengiriman ke
            for (int i = 0; i < cbbPengirimanKe.getItemCount(); i++) {
                if (pengiriman.equalsIgnoreCase(String.valueOf(cbbPengirimanKe.getItemAt(i)))) {
                    cbbPengirimanKe.setSelectedIndex(i);
                    break;
                }
            }

            // Set combo box Admin/Scanned By
            for (int i = 0; i < cbbScannedBy.getItemCount(); i++) {
                if (namaAdmin.equalsIgnoreCase(String.valueOf(cbbScannedBy.getItemAt(i)))) {
                    cbbScannedBy.setSelectedIndex(i);
                    break;
                }
            }

            cbbEditProses.setSelectedIndex(0);
        }
    }//GEN-LAST:event_tabellPackingMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.resi_tracker.component.Button btnNext;
    private com.resi_tracker.component.Button btnPrevious;
    private com.resi_tracker.component.ComboBoxCustom cbbEditProses;
    private com.resi_tracker.component.ComboBoxCustom cbbPengirimanKe;
    private com.resi_tracker.component.ComboBoxCustom cbbScannedBy;
    private com.resi_tracker.component.Button hal1;
    private com.resi_tracker.component.Button hal2;
    private com.resi_tracker.component.Button hal3;
    private com.resi_tracker.component.Button hal4;
    private com.resi_tracker.component.Button hal5;
    private com.resi_tracker.component.Button halMax;
    private com.resi_tracker.component.Button halSelanjutnya;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelHeader;
    private javax.swing.JLabel labelInfo;
    private com.resi_tracker.component.Panel panel1;
    private com.resi_tracker.component.Panel panelTable;
    private javax.swing.JSpinner spinnerShowEntries;
    private javax.swing.JTable tabellPacking;
    private com.resi_tracker.component.SearchTextField txCari;
    private com.resi_tracker.component.TextField_ txNoResi;
    // End of variables declaration//GEN-END:variables
}
