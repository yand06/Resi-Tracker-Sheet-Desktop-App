package com.resi_tracker.view;

import com.resi_tracker.component.Button;
import com.resi_tracker.component.CustomCellRenderer;
import com.resi_tracker.component.CustomHeaderRenderer;
import com.resi_tracker.component.ButtonEditor;
import com.resi_tracker.component.ButtonRenderer;
import com.resi_tracker.component.CheckBoxEditor;
import com.resi_tracker.component.CheckBoxRenderer;
import com.resi_tracker.component.ExcelExporter;
import com.resi_tracker.component.HeaderCheckBoxHandler;
import com.resi_tracker.component.ModernJSpinner;
import com.resi_tracker.component.NoBorder;
import com.resi_tracker.config.DatabaseConnection;
import com.resi_tracker.dao.DataAdmin;
import com.resi_tracker.dao.ResiDAO;
import com.resi_tracker.main.Dashboard;
import com.resi_tracker.model.Resi;
import com.resi_tracker.notification.Notification;
import com.resi_tracker.service.CustomDateChooserStyle;
import com.resi_tracker.service.ReportPrinter;
import com.resi_tracker.sound.PlaySound;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.HeadlessException;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Laporan extends javax.swing.JPanel {

    private int rowsPerPage = 10;
    private int currentPage = 1;
    private int totalPages;
    int totalData = 0;
    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    PlaySound play;
    private List<Resi> filteredData = new ArrayList<>();
    private Dashboard d;

    public Laporan() {
        initComponents();
        play = new PlaySound();
        d = new Dashboard();
        init();
    }

    private void init() {
        d.makeJDateChooserTransparent(startDate);
        d.makeJDateChooserTransparent(endDate);
        clear();
        spinnerShowEntries.setValue(rowsPerPage); // Set nilai awal 10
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
        DataAdmin.loadDataAdminForReport(cbbScannedBy);
        updateTableData();
        JTextField start = ((JTextField) startDate.getDateEditor().getUiComponent());
        JTextField end = ((JTextField) endDate.getDateEditor().getUiComponent());
        start.setHorizontalAlignment((int) CENTER_ALIGNMENT);
        end.setHorizontalAlignment((int) CENTER_ALIGNMENT);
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
    }

    private void clear() {
        startDate.setDate(new Date());
        endDate.setDate(new Date());
        cbbProses.setSelectedIndex(0);
        cbbPengiriman.setSelectedIndex(0);
        cbbScannedBy.setSelectedIndex(0);
    }

    private String capitalizeEachWord(String input) {
        String[] words = input.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1).toLowerCase());
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }

    private void updateTableData() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{
            false, "No", "Nomor Resi", "Proses", "Pengiriman ke", "Scan at", "Scanned by"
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
            String countSql = "SELECT COUNT(*) FROM resi";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            ResultSet countRs = countStmt.executeQuery();
            totalData = 0;
            if (countRs.next()) {
                totalData = countRs.getInt(1);
            }

            totalPages = (int) Math.ceil((double) totalData / rowsPerPage);

            // Ambil data sesuai halaman saat ini
            String sql = "SELECT r.no_resi, r.status, r.pengiriman, r.updated_at, a.nama_admin "
                    + "FROM resi r "
                    + "JOIN admins a ON r.admin_id = a.id "
                    + "ORDER BY r.updated_at DESC "
                    + "LIMIT ? OFFSET ?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, rowsPerPage);
            stmt.setInt(2, start);
            ResultSet rs = stmt.executeQuery();
            int no = start + 1;
            while (rs.next()) {
                String status = rs.getString("status");
                String statusFormatted;
                if (status.equalsIgnoreCase("retur_resi")) {
                    statusFormatted = "Resi Retur";
                } else if (status.equalsIgnoreCase("retur_paket")) {
                    statusFormatted = "Paket Retur";
                } else {
                    statusFormatted = capitalizeEachWord(status.replace("_", " "));
                }

                String pengiriman = (status.equalsIgnoreCase("retur_resi") || status.equalsIgnoreCase("retur_paket")) ? "-" : rs.getString("pengiriman");

                Object[] row = new Object[]{
                    false,
                    no++,
                    rs.getString("no_resi"),
                    statusFormatted,
                    pengiriman,
                    formatter.format(rs.getTimestamp("updated_at")),
                    rs.getString("nama_admin")
                };
                model.addRow(row);
            }

            tabelLaporan.setModel(model);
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
        tabelLaporan.getTableHeader().setReorderingAllowed(false);
        tabelLaporan.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelLaporan.getTableHeader().setPreferredSize(new java.awt.Dimension(100, 35));
        tabelLaporan.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelLaporan.getColumnModel().getColumn(0).setMinWidth(0);
        tabelLaporan.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelLaporan.getColumnModel().getColumn(1).setMinWidth(50);
        tabelLaporan.getColumnModel().getColumn(1).setMaxWidth(50);

        tabelLaporan.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer());
        tabelLaporan.getColumnModel().getColumn(0).setCellEditor(new CheckBoxEditor());

        HeaderCheckBoxHandler handler = new HeaderCheckBoxHandler(tabelLaporan, 0);

        handler.setSelectionListener((allSelected, noneSelected) -> {
            if (allSelected) {

            } else if (noneSelected) {
            } else {
            }
        });
        NoBorder.noBorder(jScrollPane1, tabelLaporan);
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

    private void filterData() {
        // Ambil nilai filter dari UI
        String proses = cbbProses.getSelectedItem().toString();

        String pengiriman = cbbPengiriman.getSelectedItem().toString();
        String scannedBy = cbbScannedBy.getSelectedItem().toString();

        Date start = startDate.getDate();
        Date end = endDate.getDate();

        if (start == null || end == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih tanggal awal dan akhir.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate localStart = start.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate localEnd = end.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (proses.equalsIgnoreCase("Semua")) {
            proses = null;
        }
        if (pengiriman.equalsIgnoreCase("Semua")) {
            pengiriman = null;
        }

        Integer adminId = null;
        if (!scannedBy.equalsIgnoreCase("Semua")) {
            adminId = getAdminIdByName(scannedBy);
        }

        ResiDAO resiDAO = new ResiDAO();
        filteredData = resiDAO.getResiByFilter(
                proses != null ? proses.toLowerCase() : null,
                pengiriman,
                localStart,
                localEnd,
                adminId
        );

        currentPage = 1;
        totalData = filteredData.size();
        totalPages = (int) Math.ceil((double) totalData / rowsPerPage);

        updateFilteredTable();
    }

    private void updateFilteredTable() {
        int startIndex = (currentPage - 1) * rowsPerPage;
        int endIndex = Math.min(startIndex + rowsPerPage, totalData);
        List<Resi> pageData = filteredData.subList(startIndex, endIndex);

        DefaultTableModel model = new DefaultTableModel(new Object[]{
            false, "No", "Nomor Resi", "Proses", "Pengiriman ke", "Scan at", "Scanned by"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
        };

        int no = startIndex + 1;
        for (Resi resi : pageData) {
            String status = resi.getStatus();
            String statusFormatted;
            if (status.equalsIgnoreCase("retur_resi")) {
                statusFormatted = "Resi Retur";
            } else if (status.equalsIgnoreCase("retur_paket")) {
                statusFormatted = "Paket Retur";
            } else {
                statusFormatted = capitalizeEachWord(status.replace("_", " "));
            }
            String pengiriman = (status.equalsIgnoreCase("retur_resi") || status.equalsIgnoreCase("retur_paket")) ? "-" : resi.getPengiriman();

            model.addRow(new Object[]{
                false,
                no++,
                resi.getNoResi(),
                statusFormatted,
                pengiriman,
                formatter.format(java.sql.Timestamp.valueOf(resi.getUpdatedAt())),
                resi.getAdminNama()
            });

        }

        tabelLaporan.setModel(model);
        setupTable();

        labelInfo.setText("Showing " + (startIndex + 1) + " to " + endIndex + " of " + totalData + " Entries");
        buildPaginationButtonsForFilter();
    }

    private void buildPaginationButtonsForFilter() {
        int maxButtons = 5;
        totalPages = (int) Math.ceil((double) totalData / rowsPerPage);

        btnPrevious.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);

        for (ActionListener a : btnPrevious.getActionListeners()) {
            btnPrevious.removeActionListener(a);
        }
        btnPrevious.addActionListener(e -> {
            currentPage--;
            updateFilteredTable();
        });

        for (ActionListener a : btnNext.getActionListeners()) {
            btnNext.removeActionListener(a);
        }
        btnNext.addActionListener(e -> {
            currentPage++;
            updateFilteredTable();
        });

        int pageGroup = (currentPage - 1) / maxButtons;
        int startPage = pageGroup * maxButtons + 1;
        int endPage = Math.min(startPage + maxButtons - 1, totalPages);

        com.resi_tracker.component.Button[] buttons = {hal1, hal2, hal3, hal4, hal5};
        for (Button button : buttons) {
            button.setVisible(false);
            resetPageButton(button);
        }
        halSelanjutnya.setVisible(false);
        halMax.setVisible(false);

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
                    updateFilteredTable();
                });

                btnIndex++;
            }
        }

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
                updateFilteredTable();
            });
        }
    }

    private Integer getAdminIdByName(String name) {
        String sql = "SELECT id FROM admins WHERE nama_admin = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengambil ID admin: " + e.getMessage());
        }

        return null; // Jika tidak ditemukan
    }

    private void cariNomorResi(String query) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{
            false, "No", "Nomor Resi", "Proses", "Pengiriman ke", "Scan at", "Scanned by"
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

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT r.no_resi, r.status, r.pengiriman, r.updated_at, a.nama_admin "
                    + "FROM resi r JOIN admins a ON r.admin_id = a.id "
                    + "WHERE r.no_resi LIKE ? ORDER BY r.updated_at DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + query + "%");
//            stmt.setInt(2, rowsPerPage);
//            stmt.setInt(3, (currentPage - 1) * rowsPerPage);

            ResultSet rs = stmt.executeQuery();
            int no = 1;
            while (rs.next()) {
                String status = rs.getString("status");
                String statusFormatted;
                if (status.equalsIgnoreCase("retur_resi")) {
                    statusFormatted = "Resi Retur";
                } else if (status.equalsIgnoreCase("retur_paket")) {
                    statusFormatted = "Paket Retur";
                } else {
                    statusFormatted = capitalizeEachWord(status.replace("_", " "));
                }
                String pengiriman = (status.equalsIgnoreCase("retur_resi") || status.equalsIgnoreCase("retur_paket")) ? "-" : rs.getString("pengiriman");
                Object[] row = new Object[]{
                    false,
                    no++,
                    rs.getString("no_resi"),
                    statusFormatted,
                    pengiriman,
                    formatter.format(rs.getTimestamp("updated_at")),
                    rs.getString("nama_admin"),
                    "..." // tombol aksi
                };
                model.addRow(row);
            }

            tabelLaporan.setModel(model);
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
        cbbPengiriman = new com.resi_tracker.component.ComboBoxCustom();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cbbScannedBy = new com.resi_tracker.component.ComboBoxCustom();
        btnProses = new com.resi_tracker.component.Button();
        jLabel7 = new javax.swing.JLabel();
        cbbProses = new com.resi_tracker.component.ComboBoxCustom();
        jLabel17 = new javax.swing.JLabel();
        startDate = CustomDateChooserStyle.createStyledDateChooser();
        endDate = CustomDateChooserStyle.createStyledDateChooser();
        jLabel5 = new javax.swing.JLabel();
        spinnerShowEntries = new ModernJSpinner();
        jLabel6 = new javax.swing.JLabel();
        panelTable = new com.resi_tracker.component.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelLaporan = new javax.swing.JTable();
        btnNext = new com.resi_tracker.component.Button();
        halMax = new com.resi_tracker.component.Button();
        halSelanjutnya = new com.resi_tracker.component.Button();
        hal5 = new com.resi_tracker.component.Button();
        hal4 = new com.resi_tracker.component.Button();
        hal3 = new com.resi_tracker.component.Button();
        hal2 = new com.resi_tracker.component.Button();
        hal1 = new com.resi_tracker.component.Button();
        btnPrevious = new com.resi_tracker.component.Button();
        labelInfo = new javax.swing.JLabel();
        txCari = new com.resi_tracker.component.SearchTextField();
        btnDownloadExcel = new com.resi_tracker.component.Button();
        btnPrint = new com.resi_tracker.component.Button();

        setBackground(new java.awt.Color(219, 219, 219));
        setForeground(new java.awt.Color(204, 204, 204));
        setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        setPreferredSize(new java.awt.Dimension(1095, 770));

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 30)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Laporan");

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomLeft(20);
        panel1.setRoundBottomRight(20);
        panel1.setRoundTopLeft(20);
        panel1.setRoundTopRight(20);

        cbbPengiriman.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbPengiriman.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Satu", "Dua", "Tiga", "Empat" }));
        cbbPengiriman.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        jLabel3.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("Pengiriman ke");

        jLabel4.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Scanned by");

        cbbScannedBy.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbScannedBy.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Rohman", "Muhsinin" }));
        cbbScannedBy.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        btnProses.setBackground(new java.awt.Color(4, 156, 76));
        btnProses.setForeground(new java.awt.Color(255, 255, 255));
        btnProses.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/search lap.png"))); // NOI18N
        btnProses.setText("PROSES");
        btnProses.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnProses.setIconTextGap(10);
        btnProses.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsesActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(51, 51, 51));
        jLabel7.setText("Proses");

        cbbProses.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbProses.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Packing", "Pick Up", "Resi Retur", "Paket Retur", "Cancel" }));
        cbbProses.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        jLabel17.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(51, 51, 51));
        jLabel17.setText("Tanggal");

        startDate.setBackground(new java.awt.Color(255, 255, 255));
        startDate.setDateFormatString("dd MMMMM yyyy");
        startDate.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        endDate.setBackground(new java.awt.Color(255, 255, 255));
        endDate.setDateFormatString("dd MMMMM yyyy");
        endDate.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(cbbProses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbbPengiriman, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbbScannedBy, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(startDate, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                        .addGap(0, 0, 0)
                        .addComponent(endDate, javax.swing.GroupLayout.DEFAULT_SIZE, 226, Short.MAX_VALUE)
                        .addGap(22, 22, 22))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(jLabel17)
                        .addContainerGap())))
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnProses, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(endDate, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                            .addComponent(startDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(cbbPengiriman, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cbbScannedBy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cbbProses, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)))
                .addComponent(btnProses, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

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

        tabelLaporan.setBackground(new java.awt.Color(204, 204, 204));
        tabelLaporan.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabelLaporan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "cbb", "No", "No Resi", "Proses", "Pengiriman ke", "Scan at", "Scanned by"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, false, true, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelLaporan.setRowHeight(35);
        jScrollPane1.setViewportView(tabelLaporan);
        if (tabelLaporan.getColumnModel().getColumnCount() > 0) {
            tabelLaporan.getColumnModel().getColumn(0).setMinWidth(50);
            tabelLaporan.getColumnModel().getColumn(0).setMaxWidth(50);
            tabelLaporan.getColumnModel().getColumn(1).setMinWidth(50);
            tabelLaporan.getColumnModel().getColumn(1).setMaxWidth(50);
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 343, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        btnNext.setBackground(new java.awt.Color(204, 204, 204));
        btnNext.setForeground(new java.awt.Color(51, 51, 51));
        btnNext.setText("Next");
        btnNext.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        halMax.setBackground(new java.awt.Color(204, 204, 204));
        halMax.setForeground(new java.awt.Color(51, 51, 51));
        halMax.setText("24");
        halMax.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        halSelanjutnya.setBackground(new java.awt.Color(204, 204, 204));
        halSelanjutnya.setForeground(new java.awt.Color(51, 51, 51));
        halSelanjutnya.setText("...");
        halSelanjutnya.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal5.setBackground(new java.awt.Color(204, 204, 204));
        hal5.setForeground(new java.awt.Color(51, 51, 51));
        hal5.setText("5");
        hal5.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal4.setBackground(new java.awt.Color(204, 204, 204));
        hal4.setForeground(new java.awt.Color(51, 51, 51));
        hal4.setText("4");
        hal4.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal3.setBackground(new java.awt.Color(204, 204, 204));
        hal3.setForeground(new java.awt.Color(51, 51, 51));
        hal3.setText("3");
        hal3.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal2.setBackground(new java.awt.Color(204, 204, 204));
        hal2.setForeground(new java.awt.Color(51, 51, 51));
        hal2.setText("2");
        hal2.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal1.setBackground(new java.awt.Color(204, 204, 204));
        hal1.setForeground(new java.awt.Color(51, 51, 51));
        hal1.setText("1");
        hal1.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        btnPrevious.setBackground(new java.awt.Color(204, 204, 204));
        btnPrevious.setForeground(new java.awt.Color(51, 51, 51));
        btnPrevious.setText("Previous");
        btnPrevious.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        labelInfo.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        labelInfo.setForeground(new java.awt.Color(51, 51, 51));

        btnDownloadExcel.setBackground(new java.awt.Color(4, 156, 76));
        btnDownloadExcel.setForeground(new java.awt.Color(255, 255, 255));
        btnDownloadExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Download.png"))); // NOI18N
        btnDownloadExcel.setText("Download Excel");
        btnDownloadExcel.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnDownloadExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDownloadExcelActionPerformed(evt);
            }
        });

        btnPrint.setBackground(new java.awt.Color(240, 133, 25));
        btnPrint.setForeground(new java.awt.Color(255, 255, 255));
        btnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Print.png"))); // NOI18N
        btnPrint.setText("Print");
        btnPrint.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnPrint.setIconTextGap(10);
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(labelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 318, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                    .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnDownloadExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(50, 50, 50))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(btnDownloadExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(halMax, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(halSelanjutnya, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(hal5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(hal4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(hal3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(hal2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(hal1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnPrevious, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(labelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(50, 50, 50))
                    .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnProsesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsesActionPerformed
        try {
            filterData();
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "BERHASIL DI FILTER!",
                    false);
            notif.setBackground(new Color(197, 227, 209));
            JLabel lb = notif.getLbMessageText();
            lb.setForeground(new Color(0, 151, 69));
            notif.showNotification();
            play.playSound("/com/resi_tracker/sound/Scan.mp3");
        } catch (Exception e) {
            System.out.println("Error : " + e.getMessage());
        }
    }//GEN-LAST:event_btnProsesActionPerformed

    private void btnDownloadExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDownloadExcelActionPerformed
        try {
            Dashboard d = new Dashboard();
            if (filteredData == null || filteredData.isEmpty()) {
                JOptionPane.showMessageDialog(d, "Tidak ada data yang bisa diekspor!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int opsi = JOptionPane.showConfirmDialog(
                    this,
                    "Ingin ekspor seluruh data hasil filter?\nPilih Yes untuk semua data, No untuk halaman aktif.",
                    "Export Excel",
                    JOptionPane.YES_NO_CANCEL_OPTION
            );

            if (opsi == JOptionPane.CANCEL_OPTION || opsi == JOptionPane.CLOSED_OPTION) {
                return;
            }

            boolean fullExport = (opsi == JOptionPane.YES_OPTION);

            // Buka file chooser
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Simpan Laporan Excel");
            fileChooser.setSelectedFile(new java.io.File("LaporanResi.xlsx"));

            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();

                // Pastikan ekstensi .xlsx
                if (!filePath.toLowerCase().endsWith(".xlsx")) {
                    filePath += ".xlsx";
                }

                try {
                    ExcelExporter.exportToExcel(
                            filteredData,
                            filePath, // fileName lengkap
                            fullExport,
                            currentPage,
                            rowsPerPage
                    );
                    Notification notif = new Notification((Frame) SwingUtilities
                            .getWindowAncestor(this), Notification.Type.SUCCESS,
                            Notification.Location.TOP_CENTER,
                            "Laporan berhasil disimpan:\n" + filePath,
                            false);
                    notif.setBackground(new Color(197, 227, 209));
                    JLabel lb = notif.getLbMessageText();
                    lb.setForeground(new Color(0, 151, 69));
                    notif.showNotification();
                    play.playSound("/com/resi_tracker/sound/Scan.mp3");
                } catch (HeadlessException ex) {
                    Notification notif = new Notification((Frame) SwingUtilities
                            .getWindowAncestor(this), Notification.Type.ERROR,
                            Notification.Location.TOP_CENTER,
                            "Gagal menyimpan file",
                            false);
                    notif.setBackground(new Color(197, 227, 209));
                    JLabel lb = notif.getLbMessageText();
                    lb.setForeground(new Color(0, 151, 69));
                    notif.showNotification();
                    play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
                }
            }
        } catch (HeadlessException e) {
            System.out.println("Error : " + e.getMessage());
        }
    }//GEN-LAST:event_btnDownloadExcelActionPerformed

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        try {
            new ReportPrinter().printFilteredResi(filteredData);
        } catch (Exception e) {
            System.out.println("Error : " + e.getMessage());
        }
    }//GEN-LAST:event_btnPrintActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.resi_tracker.component.Button btnDownloadExcel;
    private com.resi_tracker.component.Button btnNext;
    private com.resi_tracker.component.Button btnPrevious;
    private com.resi_tracker.component.Button btnPrint;
    private com.resi_tracker.component.Button btnProses;
    private com.resi_tracker.component.ComboBoxCustom cbbPengiriman;
    private com.resi_tracker.component.ComboBoxCustom cbbProses;
    private com.resi_tracker.component.ComboBoxCustom cbbScannedBy;
    private com.toedter.calendar.JDateChooser endDate;
    private com.resi_tracker.component.Button hal1;
    private com.resi_tracker.component.Button hal2;
    private com.resi_tracker.component.Button hal3;
    private com.resi_tracker.component.Button hal4;
    private com.resi_tracker.component.Button hal5;
    private com.resi_tracker.component.Button halMax;
    private com.resi_tracker.component.Button halSelanjutnya;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelInfo;
    private com.resi_tracker.component.Panel panel1;
    private com.resi_tracker.component.Panel panelTable;
    private javax.swing.JSpinner spinnerShowEntries;
    private com.toedter.calendar.JDateChooser startDate;
    private javax.swing.JTable tabelLaporan;
    private com.resi_tracker.component.SearchTextField txCari;
    // End of variables declaration//GEN-END:variables
}
