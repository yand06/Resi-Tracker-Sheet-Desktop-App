package com.resi_tracker.view;

import com.resi_tracker.component.Button;
import com.resi_tracker.component.CustomCellRenderer;
import com.resi_tracker.component.CustomHeaderRenderer;
import com.resi_tracker.component.ButtonEditor;
import com.resi_tracker.component.ButtonEditorAdmin;
import com.resi_tracker.component.ButtonEditorPanelAdmin;
import com.resi_tracker.component.ButtonPanelRenderer;
import com.resi_tracker.component.ButtonRenderer;
import com.resi_tracker.component.CheckBoxEditor;
import com.resi_tracker.component.CheckBoxRenderer;
import com.resi_tracker.component.HeaderCheckBoxHandler;
import com.resi_tracker.component.ModernJSpinner;
import com.resi_tracker.component.NoBorder;
import com.resi_tracker.config.DatabaseConnection;
import com.resi_tracker.dao.DataAdmin;
import com.resi_tracker.sound.PlaySound;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.HeadlessException;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Admin extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private java.util.List<Object[]> fullData = new ArrayList<>();
    private int rowsPerPage = 10;
    private int currentPage = 1;
    private int totalPages;
    int totalData = 0;

    public Admin() {
        initComponents();
        spinnerShowEntries.setValue(rowsPerPage);
        spinnerShowEntries.addChangeListener(e -> {
            Object value = spinnerShowEntries.getValue();
            if (value instanceof Integer) {
                int newVal = (Integer) value;
                if (newVal <= 0) {
                    newVal = 10; // default jika user isi 0 atau negatif
                    spinnerShowEntries.setValue(newVal);
                }
                rowsPerPage = newVal;
                currentPage = 1;
                updateTableData();
            }
        });
        updateTableData();
    }

    private void updateTableData() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{
            false, "No", "Scanned by", "Action"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 3; // checkbox & action
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
        };

        int start = (currentPage - 1) * rowsPerPage;

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Hitung total data
            String countSql = "SELECT COUNT(*) FROM admins";
            PreparedStatement countStmt = conn.prepareStatement(countSql);
            ResultSet countRs = countStmt.executeQuery();
            totalData = 0;
            if (countRs.next()) {
                totalData = countRs.getInt(1);
            }

            totalPages = (int) Math.ceil((double) totalData / rowsPerPage);
            int end = Math.min(start + rowsPerPage, totalData);

            // Ambil data sesuai halaman saat ini
            String sql = "SELECT nama_admin FROM admins ORDER BY id DESC LIMIT ? OFFSET ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, rowsPerPage);
            stmt.setInt(2, start);
            ResultSet rs = stmt.executeQuery();

            int no = start + 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                    false,
                    no++,
                    rs.getString("nama_admin"),
                    "..." // kolom aksi (bisa diisi tombol hapus)
                });
            }

            tabelAdmin.setModel(model);
            setupTable();
            labelInfo.setText("Showing " + (start + 1) + " to " + end + " of " + totalData + " Entries");

        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Gagal memuat data admin dari database.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        buildPaginationButtons();
    }

    private void setupTable() {
        tabelAdmin.getTableHeader().setReorderingAllowed(false);
        tabelAdmin.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelAdmin.getTableHeader().setPreferredSize(new java.awt.Dimension(100, 35));
        tabelAdmin.setDefaultRenderer(Object.class, new CustomCellRenderer());

        tabelAdmin.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer());
        tabelAdmin.getColumnModel().getColumn(0).setCellEditor(new CheckBoxEditor());
        tabelAdmin.getColumnModel().getColumn(0).setMinWidth(0);
        tabelAdmin.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelAdmin.getColumnModel().getColumn(1).setMinWidth(100);
        tabelAdmin.getColumnModel().getColumn(1).setMaxWidth(100);

        tabelAdmin.getColumnModel().getColumn(3).setCellRenderer(new ButtonPanelRenderer());
        tabelAdmin.getColumnModel().getColumn(3).setCellEditor(new ButtonEditorPanelAdmin(tabelAdmin));
        tabelAdmin.getColumnModel().getColumn(3).setMinWidth(100);
        tabelAdmin.getColumnModel().getColumn(3).setMaxWidth(100);

        HeaderCheckBoxHandler handler = new HeaderCheckBoxHandler(tabelAdmin, 0);

        handler.setSelectionListener((allSelected, noneSelected) -> {
            if (allSelected) {
            } else if (noneSelected) {
            } else {
            }
        });
        NoBorder.noBorder(jScrollPane1, tabelAdmin);
    }

    private void hapusSeluruhDataTerpilih() {
        int modelCol = tabelAdmin.convertColumnIndexToModel(0);
        DefaultTableModel model = (DefaultTableModel) tabelAdmin.getModel();

        // Hapus dari bawah ke atas untuk hindari index shifting
        for (int i = tabelAdmin.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) tabelAdmin.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                model.removeRow(i);
            }
        }
    }

    private void clearAllSelection() {
        int modelCol = tabelAdmin.convertColumnIndexToModel(0);
        for (int i = 0; i < tabelAdmin.getRowCount(); i++) {
            tabelAdmin.setValueAt(false, i, modelCol);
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

    private void clear() {
        txNamaAdmin.setText("");
        updateTableData();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        panel1 = new com.resi_tracker.component.Panel();
        txNamaAdmin = new com.resi_tracker.component.TextField_();
        jLabel2 = new javax.swing.JLabel();
        btnTambahAdmin = new com.resi_tracker.component.Button();
        jLabel5 = new javax.swing.JLabel();
        spinnerShowEntries = new ModernJSpinner();
        jLabel6 = new javax.swing.JLabel();
        panelTable = new com.resi_tracker.component.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelAdmin = new javax.swing.JTable();
        btnPrevious = new com.resi_tracker.component.Button();
        btnNext = new com.resi_tracker.component.Button();
        hal2 = new com.resi_tracker.component.Button();
        halMax = new com.resi_tracker.component.Button();
        halSelanjutnya = new com.resi_tracker.component.Button();
        hal4 = new com.resi_tracker.component.Button();
        hal5 = new com.resi_tracker.component.Button();
        hal1 = new com.resi_tracker.component.Button();
        hal3 = new com.resi_tracker.component.Button();
        labelInfo = new javax.swing.JLabel();
        txCari = new com.resi_tracker.component.SearchTextField();

        setBackground(new java.awt.Color(219, 219, 219));
        setForeground(new java.awt.Color(204, 204, 204));
        setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        setPreferredSize(new java.awt.Dimension(1095, 770));

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 30)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Admin");

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomLeft(20);
        panel1.setRoundBottomRight(20);
        panel1.setRoundTopLeft(20);
        panel1.setRoundTopRight(20);

        txNamaAdmin.setBackground(new java.awt.Color(219, 219, 219));
        txNamaAdmin.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txNamaAdmin.setToolTipText("");

        jLabel2.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Nama");

        btnTambahAdmin.setBackground(new java.awt.Color(4, 156, 76));
        btnTambahAdmin.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahAdmin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/add.png"))); // NOI18N
        btnTambahAdmin.setText("Tambah Admin");
        btnTambahAdmin.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnTambahAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahAdminActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txNamaAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 230, Short.MAX_VALUE)
                .addComponent(btnTambahAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txNamaAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambahAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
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

        tabelAdmin.setBackground(new java.awt.Color(204, 204, 204));
        tabelAdmin.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabelAdmin.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "cbb", "No", "Scanned By", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelAdmin.setRowHeight(35);
        tabelAdmin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelAdminMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelAdmin);
        if (tabelAdmin.getColumnModel().getColumnCount() > 0) {
            tabelAdmin.getColumnModel().getColumn(0).setMinWidth(99);
            tabelAdmin.getColumnModel().getColumn(0).setMaxWidth(99);
            tabelAdmin.getColumnModel().getColumn(1).setMinWidth(99);
            tabelAdmin.getColumnModel().getColumn(1).setMaxWidth(99);
            tabelAdmin.getColumnModel().getColumn(3).setMinWidth(120);
            tabelAdmin.getColumnModel().getColumn(3).setMaxWidth(120);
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 403, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        btnPrevious.setBackground(new java.awt.Color(204, 204, 204));
        btnPrevious.setForeground(new java.awt.Color(51, 51, 51));
        btnPrevious.setText("Previous");
        btnPrevious.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnPrevious.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreviousActionPerformed(evt);
            }
        });

        btnNext.setBackground(new java.awt.Color(204, 204, 204));
        btnNext.setForeground(new java.awt.Color(51, 51, 51));
        btnNext.setText("Next");
        btnNext.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal2.setBackground(new java.awt.Color(204, 204, 204));
        hal2.setForeground(new java.awt.Color(51, 51, 51));
        hal2.setText("2");
        hal2.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        halMax.setBackground(new java.awt.Color(204, 204, 204));
        halMax.setForeground(new java.awt.Color(51, 51, 51));
        halMax.setText("24");
        halMax.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        halSelanjutnya.setBackground(new java.awt.Color(204, 204, 204));
        halSelanjutnya.setForeground(new java.awt.Color(51, 51, 51));
        halSelanjutnya.setText("...");
        halSelanjutnya.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal4.setBackground(new java.awt.Color(204, 204, 204));
        hal4.setForeground(new java.awt.Color(51, 51, 51));
        hal4.setText("4");
        hal4.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal5.setBackground(new java.awt.Color(204, 204, 204));
        hal5.setForeground(new java.awt.Color(51, 51, 51));
        hal5.setText("5");
        hal5.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal1.setBackground(new java.awt.Color(204, 204, 204));
        hal1.setForeground(new java.awt.Color(51, 51, 51));
        hal1.setText("1");
        hal1.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        hal3.setBackground(new java.awt.Color(204, 204, 204));
        hal3.setForeground(new java.awt.Color(51, 51, 51));
        hal3.setText("3");
        hal3.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N

        labelInfo.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        labelInfo.setForeground(new java.awt.Color(51, 51, 51));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(labelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(99, 99, 99)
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
                        .addGap(0, 0, Short.MAX_VALUE))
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
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spinnerShowEntries, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(txCari, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnPrevious, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(hal5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(halSelanjutnya, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(halMax, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnNext, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(labelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(50, 50, 50))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahAdminActionPerformed
        PlaySound play = new PlaySound();
        String namaAdmin = txNamaAdmin.getText().trim();

        try {
            if (namaAdmin.isEmpty()) {
                play.playSound("/com/resi_tracker/sound/Peringatan.mp3");
                JOptionPane.showMessageDialog(this, "Nama admin tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            } else {
                if (!DataAdmin.cekDuplikasiAdmin(namaAdmin)) {
                    DataAdmin.insert(namaAdmin);
                    play.playSound("/com/resi_tracker/sound/Scan.mp3");
                    clear();
                } else {
                    play.playSound("/com/resi_tracker/sound/Error_scan.mp3");
                }
            }
        } catch (HeadlessException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahAdminActionPerformed

    private void tabelAdminMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelAdminMouseClicked

    }//GEN-LAST:event_tabelAdminMouseClicked

    private void btnPreviousActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviousActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPreviousActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.resi_tracker.component.Button btnNext;
    private com.resi_tracker.component.Button btnPrevious;
    private com.resi_tracker.component.Button btnTambahAdmin;
    private com.resi_tracker.component.Button hal1;
    private com.resi_tracker.component.Button hal2;
    private com.resi_tracker.component.Button hal3;
    private com.resi_tracker.component.Button hal4;
    private com.resi_tracker.component.Button hal5;
    private com.resi_tracker.component.Button halMax;
    private com.resi_tracker.component.Button halSelanjutnya;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelInfo;
    private com.resi_tracker.component.Panel panel1;
    private com.resi_tracker.component.Panel panelTable;
    private javax.swing.JSpinner spinnerShowEntries;
    private javax.swing.JTable tabelAdmin;
    private com.resi_tracker.component.SearchTextField txCari;
    private com.resi_tracker.component.TextField_ txNamaAdmin;
    // End of variables declaration//GEN-END:variables
}
