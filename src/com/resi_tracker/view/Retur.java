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
import com.resi_tracker.component.viewController;
import com.resi_tracker.config.DatabaseConnection;
import com.resi_tracker.dao.DataAdmin;
import com.resi_tracker.dao.ResiDAO;
import com.resi_tracker.notification.Notification;
import com.resi_tracker.sound.PlaySound;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Retur extends javax.swing.JPanel {

    private int rowsPerPage = 10;
    private int currentPage = 1;
    private int totalPages;
    int totalData = 0;
    viewController control;
    ResiDAO resi;
    PlaySound play;
    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    String noResi;
    String idAdmin;

    private enum PanelType {
        RESI_RETUR, PAKET_RETUR
    }
    private PanelType activePanel = PanelType.RESI_RETUR;

    public Retur() {
        initComponents();
        control = new viewController();
        resi = new ResiDAO();
        play = new PlaySound();
        init();
        DataAdmin.loadDataAdmin(cbbScannedBy);
        cbbScannedBy.setEnabled(true);
        cbbScannedBy.setSelectedIndex(0);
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
                refreshCurrentPanelTable();
            }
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
                        if (selected.equalsIgnoreCase("Delete")
                                && activePanel == PanelType.RESI_RETUR) {
                            ResiDAO.hapusDataReturSeluruhDataTerpilih(tabelRetur, "Resi retur");
                            play.playSound("/com/resi_tracker/sound/Scan.mp3");
                            txNoResi.setText("");
                            activePanel = PanelType.RESI_RETUR;
                            moveToResiRetur();
                            updatePanelBackground(panelResiRetur);
                            updateTableDataResiRetur();
                        } else if (selected.equalsIgnoreCase("Delete")
                                && activePanel == PanelType.PAKET_RETUR) {
                            ResiDAO.hapusDataReturSeluruhDataTerpilih(tabelRetur, "Paket retur");
                            play.playSound("/com/resi_tracker/sound/Scan.mp3");
                            txNoResi.setText("");
                            activePanel = PanelType.PAKET_RETUR;
                            moveToPaketRetur();
                            updatePanelBackground(panelPaketRetur);
                            updateTableDataPaketRetur();
                        }
                    }
                }
            }
        });
        cbbScannedBy.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) e.getItem();
                loadIdAdmin();
            }
        });
    }

    private void init() {
        updatePanelBackground(panelResiRetur);
        updateTableDataPaketRetur();
        updateTableDataResiRetur();
        moveToResiRetur();
        checkTable();
    }

    private void refreshCurrentPanelTable() {
        if (activePanel == PanelType.RESI_RETUR) {
            updateTableDataResiRetur();
        } else if (activePanel == PanelType.PAKET_RETUR) {
            updateTableDataPaketRetur();
        }
    }

    private void moveToResiRetur() {
        for (java.awt.event.ActionListener al : txNoResi.getActionListeners()) {
            txNoResi.removeActionListener(al);
        }
        txNoResi.addActionListener((java.awt.event.ActionEvent evt) -> {
            updateResiRetur();
        });
        txNoResi.setText("");
    }

    private void moveToPaketRetur() {
        for (java.awt.event.ActionListener al : txNoResi.getActionListeners()) {
            txNoResi.removeActionListener(al);
        }
        txNoResi.addActionListener((java.awt.event.ActionEvent evt) -> {
            updatePaketRetur();
        });
        txNoResi.setText("");
    }

    private void updatePanelBackground(com.resi_tracker.component.Panel clickPanel) {
        com.resi_tracker.component.Panel[] panels = {
            panelResiRetur,
            panelPaketRetur
        };
        control.setCursorPanel(panels);

        JLabel[] labels = {
            labelResiRetur,
            labelPaketRetur
        };

        Color activePanelColor = new Color(4, 156, 76);
        Color inactivePanelColor = Color.WHITE;
        Color activeTextColor = Color.WHITE;
        Color inactiveTextColor = new Color(204, 204, 204);

        for (int i = 0; i < panels.length; i++) {
            boolean isActive = panels[i] == clickPanel;

            if (panels[i] != null) {
                panels[i].setBackground(isActive ? activePanelColor : inactivePanelColor);
            }

            if (labels[i] != null) {
                labels[i].setForeground(isActive ? activeTextColor : inactiveTextColor);
            }
        }
    }

    private void setupTable() {
        tabelRetur.getTableHeader().setReorderingAllowed(false);
        tabelRetur.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelRetur.getTableHeader().setPreferredSize(new java.awt.Dimension(100, 35));
        tabelRetur.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelRetur.getColumnModel().getColumn(0).setMinWidth(50);
        tabelRetur.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelRetur.getColumnModel().getColumn(1).setMinWidth(50);
        tabelRetur.getColumnModel().getColumn(1).setMaxWidth(50);
        tabelRetur.getColumnModel().getColumn(3).setMinWidth(0);
        tabelRetur.getColumnModel().getColumn(3).setMaxWidth(0);

        tabelRetur.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer());
        tabelRetur.getColumnModel().getColumn(0).setCellEditor(new CheckBoxEditor());

        tabelRetur.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        tabelRetur.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(tabelRetur));
        tabelRetur.getColumnModel().getColumn(6).setMinWidth(70);
        tabelRetur.getColumnModel().getColumn(6).setMaxWidth(70);

        HeaderCheckBoxHandler handler = new HeaderCheckBoxHandler(tabelRetur, 0);

        handler.setSelectionListener((allSelected, noneSelected) -> {
            if (allSelected) {
            } else if (noneSelected) {
            } else {
            }
        });
        NoBorder.noBorder(jScrollPane1, tabelRetur);
    }

    private void updateResiRetur() {
        String input = txNoResi.getText();
        String scannedBy = cbbScannedBy.getSelectedItem().toString();

        if (scannedBy == null || scannedBy.trim().isEmpty()) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            txNoResi.setText("");
            return;
        }
        if (input == null || input.trim().isEmpty()) {
            return;
        }

        if (resi.isResiExistsResiRetur(input)) {
            play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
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
        // Cek VALIDASI resi
        if (!resi.isValidForResiRetur(input)) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    input + " Tidak Terdaftar!", false);
            notif.setBackground(new Color(250, 218, 219));
            JLabel newLabel = notif.getLbMessageText();
            newLabel.setForeground(new Color(233, 55, 62));
            notif.showNotification();
            txNoResi.setText("");
            return;
        }
        int id = 0;
        if (idAdmin != null) {
            id = Integer.parseInt(idAdmin);
        }
        if (input != null || !input.trim().isEmpty()) {
            try {
                boolean success = resi.updateResiStatus(input, "retur_resi", id);
                if (success) {
                    play.playSound("/com/resi_tracker/sound/Scan.mp3");
                    txNoResi.setText("");
                    activePanel = PanelType.RESI_RETUR;
                    moveToResiRetur();
                    updatePanelBackground(panelResiRetur);
                    updateTableDataResiRetur();
                } else {
                    txNoResi.setText("");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

    }

    private void updatePaketRetur() {
        String input = txNoResi.getText();
        String scannedBy = cbbScannedBy.getSelectedItem().toString();

        if (scannedBy == null || scannedBy.trim().isEmpty()) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            System.out.println("Scanned By Tidak Boleh Kosong");
            txNoResi.setText("");
            return;
        }
        if (input == null || input.trim().isEmpty()) {
            return;
        }

        if (resi.isResiExistsPaketRetur(input)) {
            play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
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
        // Cek VALIDASI resi
        if (!resi.isValidForReturPaket(input)) {
            play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    input + " Tidak Terdaftar!", false);
            notif.setBackground(new Color(250, 218, 219));
            JLabel newLabel = notif.getLbMessageText();
            newLabel.setForeground(new Color(233, 55, 62));
            notif.showNotification();
            txNoResi.setText("");
            return;
        }
        // Update data
        // Simpan ke DB
        int id = 0;
        if (idAdmin != null) {
            id = Integer.parseInt(idAdmin);
        }
        try {
            resi.updateResiStatus(input, "retur_paket", id);
            play.playSound("/com/resi_tracker/sound/Scan.mp3");
            txNoResi.setText("");
            activePanel = PanelType.PAKET_RETUR;
            moveToPaketRetur();
            updatePanelBackground(panelPaketRetur);
            updateTableDataPaketRetur();
        } catch (Exception ex) {
            txNoResi.setText("");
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

    private void updateTableDataResiRetur() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{false, "No", "Nomor Resi", "Pengiriman ke", "Scan at", "Scanned by", "Action"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 6;
            }
        };

        int start = (currentPage - 1) * rowsPerPage;

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Hitung total data
            String countSql = "SELECT COUNT(*) FROM resi WHERE status = 'retur_resi'";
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
                    + "WHERE r.status = 'retur_resi' "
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

            tabelRetur.setModel(model);
            setupTable();

            int end = Math.min(start + rowsPerPage, totalData);
            labelResiRetur.setText("Resi Retur (" + totalData + ")");
            labelInfo.setText("Showing " + (start + 1) + " to " + end + " of " + totalData + " Entries");

        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Gagal memuat data dari database.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        buildPaginationButtons();
    }

    private void updateTableDataPaketRetur() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{false, "No", "Nomor Resi", "Pengiriman ke", "Scan at", "Scanned by", "Action"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 6;
            }
        };

        int start = (currentPage - 1) * rowsPerPage;

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Hitung total data
            String countSql = "SELECT COUNT(*) FROM resi WHERE status = 'retur_paket'";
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
                    + "WHERE r.status = 'retur_paket' "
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

            tabelRetur.setModel(model);
            setupTable();

            int end = Math.min(start + rowsPerPage, totalData);
            setTotalResiRetur();
            labelPaketRetur.setText("Paket Retur (" + totalData + ")");
            labelInfo.setText("Showing " + (start + 1) + " to " + end + " of " + totalData + " Entries");

        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Gagal memuat data dari database.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        buildPaginationButtons();
    }

    private void setTotalResiRetur() {
        int totalDataResi = 0;
        try (Connection conn = DatabaseConnection.getConnection()) {
            String countSql = "SELECT COUNT(*) FROM resi WHERE status = 'retur_resi'";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            ResultSet countRs = countStmt.executeQuery();
            if (countRs.next()) {
                totalDataResi = countRs.getInt(1);
            }
            labelResiRetur.setText("Resi Retur (" + totalDataResi + ")");
            labelResiRetur.revalidate();  // Pastikan layout di-refresh
            labelResiRetur.repaint();     // Paksa redraw label
        } catch (SQLException e) {
            e.printStackTrace();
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
//            updateTableDataResiRetur();
            refreshCurrentPanelTable();

        });

        for (ActionListener a : btnNext.getActionListeners()) {
            btnNext.removeActionListener(a);
        }
        btnNext.addActionListener(e -> {
            currentPage++;
//            updateTableDataResiRetur();
            refreshCurrentPanelTable();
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
                    updateTableDataResiRetur();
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
                updateTableDataResiRetur();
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

    private void checkTable() {
        int selectedRow = tabelRetur.getSelectedRow();
        if (selectedRow == -1) {
            cbbEditProses.removeAllItems();
            cbbEditProses.addItem("Edit Proses");
        } else {
            cbbEditProses.removeAllItems();
            cbbEditProses.addItem("Edit Proses");
            cbbEditProses.addItem("Delete");
        }
    }

    private void cariNomorResi(String query) {
        String status = "";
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

        if (activePanel == PanelType.RESI_RETUR) {
            status = "retur_resi";
        } else if (activePanel == PanelType.PAKET_RETUR) {
            status = "retur_paket";
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT r.no_resi, r.pengiriman, r.created_at, a.nama_admin "
                    + "FROM resi r JOIN admins a ON r.admin_id = a.id "
                    + "WHERE r.no_resi LIKE ? AND status = '" + status + "' "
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

            tabelRetur.setModel(model);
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
        jLabel4 = new javax.swing.JLabel();
        cbbScannedBy = new com.resi_tracker.component.ComboBoxCustom();
        cbbEditProses = new com.resi_tracker.component.ComboBoxCustom();
        jLabel5 = new javax.swing.JLabel();
        spinnerShowEntries = new ModernJSpinner();
        jLabel6 = new javax.swing.JLabel();
        panelTable = new com.resi_tracker.component.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelRetur = new javax.swing.JTable();
        panelPaketRetur = new com.resi_tracker.component.Panel();
        labelPaketRetur = new javax.swing.JLabel();
        panelResiRetur = new com.resi_tracker.component.Panel();
        labelResiRetur = new javax.swing.JLabel();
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
        jLabel1.setText("Retur");

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomLeft(20);
        panel1.setRoundBottomRight(20);
        panel1.setRoundTopLeft(20);
        panel1.setRoundTopRight(20);

        txNoResi.setBackground(new java.awt.Color(219, 219, 219));

        jLabel2.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Input no resi");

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
                    .addComponent(txNoResi, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbbScannedBy, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(25, 25, 25))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txNoResi, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbbScannedBy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
        );

        cbbEditProses.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbEditProses.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Edit Proses", "-" }));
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

        tabelRetur.setBackground(new java.awt.Color(204, 204, 204));
        tabelRetur.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabelRetur.setModel(new javax.swing.table.DefaultTableModel(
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
        tabelRetur.setRowHeight(35);
        tabelRetur.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelReturMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelRetur);
        if (tabelRetur.getColumnModel().getColumnCount() > 0) {
            tabelRetur.getColumnModel().getColumn(0).setMinWidth(50);
            tabelRetur.getColumnModel().getColumn(0).setMaxWidth(50);
            tabelRetur.getColumnModel().getColumn(1).setMinWidth(50);
            tabelRetur.getColumnModel().getColumn(1).setMaxWidth(50);
            tabelRetur.getColumnModel().getColumn(3).setMinWidth(0);
            tabelRetur.getColumnModel().getColumn(3).setMaxWidth(0);
            tabelRetur.getColumnModel().getColumn(6).setMinWidth(70);
            tabelRetur.getColumnModel().getColumn(6).setMaxWidth(70);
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 339, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        panelPaketRetur.setBackground(new java.awt.Color(255, 255, 255));
        panelPaketRetur.setRoundBottomRight(15);
        panelPaketRetur.setRoundTopRight(15);
        panelPaketRetur.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelPaketReturMouseClicked(evt);
            }
        });

        labelPaketRetur.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        labelPaketRetur.setForeground(new java.awt.Color(204, 204, 204));
        labelPaketRetur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelPaketRetur.setText("Paket retur (0)");

        javax.swing.GroupLayout panelPaketReturLayout = new javax.swing.GroupLayout(panelPaketRetur);
        panelPaketRetur.setLayout(panelPaketReturLayout);
        panelPaketReturLayout.setHorizontalGroup(
            panelPaketReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelPaketReturLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(labelPaketRetur, javax.swing.GroupLayout.DEFAULT_SIZE, 221, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelPaketReturLayout.setVerticalGroup(
            panelPaketReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPaketReturLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(labelPaketRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelResiRetur.setBackground(new java.awt.Color(4, 156, 76));
        panelResiRetur.setRoundBottomLeft(15);
        panelResiRetur.setRoundTopLeft(15);
        panelResiRetur.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelResiReturMouseClicked(evt);
            }
        });

        labelResiRetur.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        labelResiRetur.setForeground(new java.awt.Color(255, 255, 255));
        labelResiRetur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelResiRetur.setText("Resi retur (3)");

        javax.swing.GroupLayout panelResiReturLayout = new javax.swing.GroupLayout(panelResiRetur);
        panelResiRetur.setLayout(panelResiReturLayout);
        panelResiReturLayout.setHorizontalGroup(
            panelResiReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelResiReturLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(labelResiRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        panelResiReturLayout.setVerticalGroup(
            panelResiReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelResiReturLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(labelResiRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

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

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panelResiRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(panelPaketRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 63, Short.MAX_VALUE)
                        .addComponent(cbbEditProses, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 62, Short.MAX_VALUE)
                        .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(labelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(103, 103, 103)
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
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel6)))
                        .addGap(0, 0, 0)))
                .addGap(50, 50, 50))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbbEditProses, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelPaketRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelResiRetur, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void panelResiReturMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelResiReturMouseClicked
        activePanel = PanelType.RESI_RETUR;
        moveToResiRetur();
        updatePanelBackground(panelResiRetur);
        updateTableDataResiRetur();
        Notification notif = new Notification((Frame) SwingUtilities
                .getWindowAncestor(this), Notification.Type.SUCCESS,
                Notification.Location.TOP_CENTER,
                "TABEL RESI RETUR", false);
        notif.setBackground(new Color(197, 227, 209));
        JLabel label = notif.getLbMessageText();
        JLabel lbIcon = notif.getLbIcon();
        label.setForeground(new Color(0, 151, 69));
        label.setHorizontalAlignment((int) CENTER_ALIGNMENT);
        lbIcon.setVisible(false);
        notif.showNotification();
    }//GEN-LAST:event_panelResiReturMouseClicked

    private void panelPaketReturMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelPaketReturMouseClicked
        activePanel = PanelType.PAKET_RETUR;
        moveToPaketRetur();
        updatePanelBackground(panelPaketRetur);
        updateTableDataPaketRetur();
        Notification notif = new Notification((Frame) SwingUtilities
                .getWindowAncestor(this), Notification.Type.SUCCESS,
                Notification.Location.TOP_CENTER,
                "TABEL PAKET RETUR", false);
        notif.setBackground(new Color(197, 227, 209));
        JLabel label = notif.getLbMessageText();
        JLabel lbIcon = notif.getLbIcon();
        label.setForeground(new Color(0, 151, 69));
        label.setHorizontalAlignment((int) CENTER_ALIGNMENT);
        lbIcon.setVisible(false);
        notif.showNotification();
    }//GEN-LAST:event_panelPaketReturMouseClicked

    private void tabelReturMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelReturMouseClicked
        int selectedRow = tabelRetur.getSelectedRow();
        int selectedCol = tabelRetur.getSelectedColumn();
        checkTable();
        if (selectedRow >= 0) {
            if (selectedCol != 0) {
                Boolean isChecked = (Boolean) tabelRetur.getValueAt(selectedRow, 0);
                tabelRetur.setValueAt(!Boolean.TRUE.equals(isChecked), selectedRow, 0);
            }
            noResi = tabelRetur.getValueAt(selectedRow, 2).toString();
            String namaAdmin = tabelRetur.getValueAt(selectedRow, 5).toString();

            // Set nilai ke komponen input
//            txNoResi.setText(noResi);
            // Set combo box Admin/Scanned By
            for (int i = 0; i < cbbScannedBy.getItemCount(); i++) {
                if (namaAdmin.equalsIgnoreCase(String.valueOf(cbbScannedBy.getItemAt(i)))) {
                    cbbScannedBy.setSelectedIndex(i);
                    break;
                }
            }

            // Siapkan combo edit proses
            cbbEditProses.setSelectedIndex(0);
        }
    }//GEN-LAST:event_tabelReturMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.resi_tracker.component.Button btnNext;
    private com.resi_tracker.component.Button btnPrevious;
    private com.resi_tracker.component.ComboBoxCustom cbbEditProses;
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
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelInfo;
    private javax.swing.JLabel labelPaketRetur;
    private javax.swing.JLabel labelResiRetur;
    private com.resi_tracker.component.Panel panel1;
    private com.resi_tracker.component.Panel panelPaketRetur;
    private com.resi_tracker.component.Panel panelResiRetur;
    private com.resi_tracker.component.Panel panelTable;
    private javax.swing.JSpinner spinnerShowEntries;
    private javax.swing.JTable tabelRetur;
    private com.resi_tracker.component.SearchTextField txCari;
    private com.resi_tracker.component.TextField_ txNoResi;
    // End of variables declaration//GEN-END:variables
}
