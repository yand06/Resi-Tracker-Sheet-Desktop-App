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
import com.resi_tracker.main.Dashboard;
import com.resi_tracker.model.Resi;
import com.resi_tracker.notification.Notification;
import com.resi_tracker.notification.NotificationList;
import com.resi_tracker.sound.PlaySound;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class PickUp extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private int rowsPerPage = 10;
    private int currentPage = 1;
    private int totalPages;
    int totalData = 0;
    PlaySound play;
    private String idAdmin;
    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    String noResi = "";
    String pengiriman = null;

    public PickUp() {
        initComponents();
        updateTableData();
        getPengirimanKeTerakhirDariPacking();
        play = new PlaySound();
        checkTable();
        cbbScannedBy.setEnabled(true);
        spinnerShowEntries.setValue(rowsPerPage);
        spinnerShowEntries.addChangeListener(e -> {
            Object value = spinnerShowEntries.getValue();
            if (value instanceof Integer) {
                int newVal = (Integer) value;
                if (newVal <= 0) {
                    newVal = 10;
                    spinnerShowEntries.setValue(newVal);
                }
                rowsPerPage = newVal;
                currentPage = 1;
                updateTableData();
            }
        });
        cbbScannedBy.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) e.getItem();
                loadIdAdmin();
            }
        });
        updatePickUp();
        DataAdmin.loadDataAdmin(cbbScannedBy);
        txNoResi.addActionListener((java.awt.event.ActionEvent evt) -> {
            // Aksi ketika Enter ditekan
            updateResiToPickUp();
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
        cbbPengirimanKe.setEnabled(false);
    }

    public void setScannedBy() {
        cbbScannedBy.setSelectedIndex(0);
    }

    public String getPengirimanKeTerakhirDariPacking() {
        String sql = "SELECT pengiriman FROM resi WHERE status = 'packing' ORDER BY updated_at DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                pengiriman = rs.getString("pengiriman").trim();
                cbbPengirimanKe.setSelectedItem(pengiriman);
                System.out.println("Pengiriman Terakhir dari Packing : " + pengiriman);
                System.out.println("Item count: " + cbbPengirimanKe.getItemCount());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pengiriman;
    }

    public void setPengirimanTerakhir(String item) {
        cbbPengirimanKe.setSelectedItem(item);
    }

    private void setupTable() {
        tabelPickUp.getTableHeader().setReorderingAllowed(false);
        tabelPickUp.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelPickUp.getTableHeader().setPreferredSize(new java.awt.Dimension(100, 35));
        tabelPickUp.setDefaultRenderer(Object.class, new CustomCellRenderer());

        tabelPickUp.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer());
        tabelPickUp.getColumnModel().getColumn(0).setCellEditor(new CheckBoxEditor());
        tabelPickUp.getColumnModel().getColumn(0).setMinWidth(50);
        tabelPickUp.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelPickUp.getColumnModel().getColumn(1).setMinWidth(50);
        tabelPickUp.getColumnModel().getColumn(1).setMaxWidth(50);

        tabelPickUp.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        tabelPickUp.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(tabelPickUp));
        tabelPickUp.getColumnModel().getColumn(6).setMinWidth(70);
        tabelPickUp.getColumnModel().getColumn(6).setMaxWidth(70);

        HeaderCheckBoxHandler handler = new HeaderCheckBoxHandler(tabelPickUp, 0);

        handler.setSelectionListener((allSelected, noneSelected) -> {
            if (allSelected) {
            } else if (noneSelected) {
            } else {
            }
        });
        NoBorder.noBorder(jScrollPane1, tabelPickUp);
    }

    private void hapusSeluruhDataTerpilih() {
        int modelCol = tabelPickUp.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = tabelPickUp.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) tabelPickUp.getModel();

        List<String> resiTerhapus = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = tabelPickUp.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) tabelPickUp.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = tabelPickUp.getValueAt(i, resiCol);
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
                for (int i = tabelPickUp.getRowCount() - 1; i >= 0; i--) {
                    Boolean selected = (Boolean) tabelPickUp.getValueAt(i, modelCol);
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
        int modelCol = tabelPickUp.convertColumnIndexToModel(0);
        for (int i = 0; i < tabelPickUp.getRowCount(); i++) {
            tabelPickUp.setValueAt(false, i, modelCol);
        }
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
            String countSql = "SELECT COUNT(*) FROM resi WHERE status = 'pickup'";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            ResultSet countRs = countStmt.executeQuery();
            totalData = 0;
            if (countRs.next()) {
                totalData = countRs.getInt(1);
            }

            totalPages = (int) Math.ceil((double) totalData / rowsPerPage);

            // Ambil data sesuai halaman saat ini
            String sql = "SELECT r.no_resi, r.pengiriman, r.updated_at, a.nama_admin "
                    + "FROM resi r "
                    + "JOIN admins a ON r.admin_id = a.id "
                    + "WHERE r.status = 'pickup' "
                    + "ORDER BY r.updated_at DESC "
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
                    formatter.format(rs.getTimestamp("updated_at")),
                    rs.getString("nama_admin"),
                    "..." // tombol aksi
                };
                model.addRow(row);
            }

            tabelPickUp.setModel(model);
            setupTable();

            int end = Math.min(start + rowsPerPage, totalData);
            labelInfo.setText("Showing " + (start + 1) + " to " + end + " of " + totalData + " Entries");

        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Gagal memuat data dari database.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        buildPaginationButtons();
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

    public void clear() {
        txNoResi.setText("");
        cbbPengirimanKe.setSelectedIndex(0);
        cbbScannedBy.setSelectedIndex(0);
        cbbEditProses.setSelectedIndex(0);
        clearAllSelection();
        updateTableData();
    }

    private void updatePickUp() {
        cbbEditProses.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = e.getItem().toString();
                if (!selected.equalsIgnoreCase("Edit Proses")) {
                    ResiDAO resi = new ResiDAO();
                    if (!noResi.isEmpty()) {
                        if (selected.equalsIgnoreCase("Cancel")) {
                            try {
//                                resi.updateResiStatus(noResi, selected);
                                ResiDAO.cancelSeluruhDataTerpilih(tabelPickUp, selected);
                                play.playSound("/com/resi_tracker/sound/Scan.mp3");
                                clear();
                            } catch (Exception ex) {
                                play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
                                ex.printStackTrace();
                            }
                        } else if (selected.equalsIgnoreCase("Delete")) {
                            int confirm = JOptionPane.showConfirmDialog(
                                    SwingUtilities.getWindowAncestor(tabelPickUp),
                                    "Apakah kamu yakin mau hapus data ini?",
                                    "Konfirmasi Hapus",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.WARNING_MESSAGE
                            );
                            if (confirm == JOptionPane.YES_OPTION) {
//                                resi.deleteResi(noResi);
                                ResiDAO.hapusSeluruhDataTerpilih(tabelPickUp);
                                play.playSound("/com/resi_tracker/sound/Scan.mp3");
                                clear();
                            } else {
                                clear();
                            }
                        }
                    }
                }
            }
        });
    }

    private void checkTable() {
        int selectedRow = tabelPickUp.getSelectedRow();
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

    private void updateResiToPickUp() {
        ResiDAO resiDAO = new ResiDAO();
        String resi = txNoResi.getText();
        String scannedBy = cbbScannedBy.getSelectedItem().toString();

        if (scannedBy == null || scannedBy.trim().isEmpty()) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            txNoResi.setText("");
            return;
        }
        if (resi == null || resi.trim().isEmpty()) {
            return;
        }

        // Cek duplikasi resi
        if (resiDAO.isResiExistsPickUp(resi)) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    noResi + " Sudah pernah di scan!",
                    false);
            notif.setBackground(new Color(250, 218, 219));
            JLabel newLabel = notif.getLbMessageText();
            newLabel.setForeground(new Color(233, 55, 62));
            notif.showNotification();
            txNoResi.setText("");
            return;
        }
        if (!resiDAO.isValidForPickUp(resi) && !resi.isEmpty()) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    noResi + " Tidak Terdaftar!",
                    false);
            notif.setBackground(new Color(250, 218, 219));
            JLabel newLabel = notif.getLbMessageText();
            newLabel.setForeground(new Color(233, 55, 62));
            notif.showNotification();
            txNoResi.setText("");
            return;
        }
        if (resi == null || resi.trim().isEmpty()) {
            txNoResi.setText("");
            System.out.println("Nomor Resi Kosong");
        }
        // Update data
        // Simpan ke DB
        int id = 0;
        if (idAdmin != null) {
            id = Integer.parseInt(idAdmin);
        }
        try {
            resiDAO.updateResiStatus(resi, "pickup", id);
            play.playSound("/com/resi_tracker/sound/Scan.mp3");
            updateTableData();
            txNoResi.setText("");
        } catch (Exception ex) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            ex.printStackTrace();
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
                    + "WHERE r.no_resi LIKE ? AND status = 'pickup'"
                    + "ORDER BY r.created_at DESC";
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

            tabelPickUp.setModel(model);
            setupTable();
            buildPaginationButtons();

            labelInfo.setText("Menampilkan hasil pencarian untuk: " + query);
        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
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
        tabelPickUp = new javax.swing.JTable();
        btnCekStatus = new com.resi_tracker.component.Button();
        labelInfo = new javax.swing.JLabel();
        btnPrevious = new com.resi_tracker.component.Button();
        hal1 = new com.resi_tracker.component.Button();
        hal2 = new com.resi_tracker.component.Button();
        hal3 = new com.resi_tracker.component.Button();
        hal4 = new com.resi_tracker.component.Button();
        hal5 = new com.resi_tracker.component.Button();
        halSelanjutnya = new com.resi_tracker.component.Button();
        halMax = new com.resi_tracker.component.Button();
        btnNext = new com.resi_tracker.component.Button();
        txCari = new com.resi_tracker.component.SearchTextField();

        setBackground(new java.awt.Color(219, 219, 219));
        setForeground(new java.awt.Color(204, 204, 204));
        setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        setPreferredSize(new java.awt.Dimension(1095, 770));

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 30)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Pick Up");

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomLeft(20);
        panel1.setRoundBottomRight(20);
        panel1.setRoundTopLeft(20);
        panel1.setRoundTopRight(20);

        txNoResi.setBackground(new java.awt.Color(219, 219, 219));

        jLabel2.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Input no resi");

        cbbPengirimanKe.setBackground(new java.awt.Color(255,255,255,0));
        cbbPengirimanKe.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "       ", "Satu", "Dua", "Tiga", "Empat" }));
        cbbPengirimanKe.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        jLabel3.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("Pengiriman ke");

        jLabel4.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Scanned by");

        cbbScannedBy.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbScannedBy.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Rohman", "Muhsinin" }));
        cbbScannedBy.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txNoResi, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 215, Short.MAX_VALUE)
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
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbbPengirimanKe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txNoResi, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbbScannedBy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(25, 25, 25))
        );

        cbbEditProses.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbEditProses.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Edit Proses", "Pick Up" }));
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

        tabelPickUp.setBackground(new java.awt.Color(204, 204, 204));
        tabelPickUp.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabelPickUp.setModel(new javax.swing.table.DefaultTableModel(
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
        tabelPickUp.setRowHeight(35);
        tabelPickUp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelPickUpMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelPickUp);
        if (tabelPickUp.getColumnModel().getColumnCount() > 0) {
            tabelPickUp.getColumnModel().getColumn(0).setMinWidth(50);
            tabelPickUp.getColumnModel().getColumn(0).setMaxWidth(50);
            tabelPickUp.getColumnModel().getColumn(1).setMinWidth(50);
            tabelPickUp.getColumnModel().getColumn(1).setMaxWidth(50);
            tabelPickUp.getColumnModel().getColumn(6).setMinWidth(70);
            tabelPickUp.getColumnModel().getColumn(6).setMaxWidth(70);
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 404, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        btnCekStatus.setBackground(new java.awt.Color(4, 156, 76));
        btnCekStatus.setForeground(new java.awt.Color(255, 255, 255));
        btnCekStatus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/ceklis.png"))); // NOI18N
        btnCekStatus.setText("Cek Status");
        btnCekStatus.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnCekStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekStatusActionPerformed(evt);
            }
        });

        labelInfo.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        labelInfo.setForeground(new java.awt.Color(51, 51, 51));

        btnPrevious.setBackground(new java.awt.Color(204, 204, 204));
        btnPrevious.setForeground(new java.awt.Color(51, 51, 51));
        btnPrevious.setText("Previous");
        btnPrevious.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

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

        btnNext.setBackground(new java.awt.Color(204, 204, 204));
        btnNext.setForeground(new java.awt.Color(51, 51, 51));
        btnNext.setText("Next");
        btnNext.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(labelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(111, 111, 111)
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
                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelTable, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel6)
                        .addGap(80, 80, 80)
                        .addComponent(cbbEditProses, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(50, 50, 50)
                        .addComponent(btnCekStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 93, Short.MAX_VALUE)
                        .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(50, 50, 50))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(29, 29, 29)
                                .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cbbEditProses, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnCekStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(labelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnPrevious, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(halSelanjutnya, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(halMax, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(50, 50, 50))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekStatusActionPerformed
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlBelumScan = "SELECT no_resi FROM resi WHERE status = 'packing'";
            PreparedStatement stmt = conn.prepareStatement(sqlBelumScan);
            ResultSet rs = stmt.executeQuery();

            ArrayList<String> belumScanList = new ArrayList<>();
            while (rs.next()) {
                belumScanList.add(rs.getString("no_resi"));
            }

            if (belumScanList.isEmpty()) {
                // Semua sudah pickup (scanned)
                Notification notifSiapPickUp = new Notification((Frame) SwingUtilities
                        .getWindowAncestor(this), Notification.Type.SUCCESS,
                        Notification.Location.TOP_CENTER,
                        "SIAP UNTUK DI PICK UP!",
                        false);
                notifSiapPickUp.setBackground(new Color(197, 227, 209));
                JLabel labelSiapPickUp = notifSiapPickUp.getLbMessageText();
                labelSiapPickUp.setForeground(new Color(0, 151, 69));
                notifSiapPickUp.showNotification();
                play.playSound("/com/resi_tracker/sound/Scan.mp3");
            } else {
                if (belumScanList.isEmpty()) {
                    Notification notifSiapPickUp = new Notification((Frame) SwingUtilities
                            .getWindowAncestor(this), Notification.Type.SUCCESS,
                            Notification.Location.TOP_CENTER,
                            "SIAP UNTUK DI PICK UP!",
                            false);
                    notifSiapPickUp.setBackground(new Color(197, 227, 209));
                    JLabel labelSiapPickUp = notifSiapPickUp.getLbMessageText();
                    labelSiapPickUp.setForeground(new Color(0, 151, 69));
                    notifSiapPickUp.showNotification();
                    play.playSound("/com/resi_tracker/sound/Scan.mp3");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < belumScanList.size(); i++) {
                        sb.append(belumScanList.get(i));
                        if (i < belumScanList.size() - 1) {
                            sb.append("  |  ");
                        }
                    }

                    String fullMessage = "\t Paket Belum Masuk : \n\n" + sb.toString();

                    NotificationList notifBelumMasuk = new NotificationList((Frame) SwingUtilities
                            .getWindowAncestor(this), NotificationList.Type.ERROR,
                            NotificationList.Location.TOP_CENTER,
                            fullMessage,
                            true);
                    notifBelumMasuk.setBackground(new Color(249, 201, 149));
                    JTextArea labelBelumMasuk = notifBelumMasuk.getLbMessageText();
                    labelBelumMasuk.setForeground(new Color(212, 71, 39));
                    notifBelumMasuk.showNotification();

                    play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(PickUp.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan saat memeriksa status resi.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCekStatusActionPerformed

    private void tabelPickUpMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelPickUpMouseClicked
        int selectedRow = tabelPickUp.getSelectedRow();
        int selectedCol = tabelPickUp.getSelectedColumn();
        checkTable();
        if (selectedRow >= 0) {
            if (selectedCol != 0) {
                Boolean isChecked = (Boolean) tabelPickUp.getValueAt(selectedRow, 0);
                tabelPickUp.setValueAt(!Boolean.TRUE.equals(isChecked), selectedRow, 0);
            }
            noResi = tabelPickUp.getValueAt(selectedRow, 2).toString();
            String pengiriman = tabelPickUp.getValueAt(selectedRow, 3).toString();
            String namaAdmin = tabelPickUp.getValueAt(selectedRow, 5).toString();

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

            // Siapkan combo edit proses
            cbbEditProses.setSelectedIndex(0); // default ke "Edit Proses"
        }
    }//GEN-LAST:event_tabelPickUpMouseClicked

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnNextActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.resi_tracker.component.Button btnCekStatus;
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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelInfo;
    private com.resi_tracker.component.Panel panel1;
    private com.resi_tracker.component.Panel panelTable;
    private javax.swing.JSpinner spinnerShowEntries;
    private javax.swing.JTable tabelPickUp;
    private com.resi_tracker.component.SearchTextField txCari;
    private com.resi_tracker.component.TextField_ txNoResi;
    // End of variables declaration//GEN-END:variables
}
