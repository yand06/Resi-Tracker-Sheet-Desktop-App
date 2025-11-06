package com.resi_tracker.dao;

import com.resi_tracker.config.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.resi_tracker.model.Resi;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ResiDAO {

    // CREATE - Insert resi baru (untuk halaman PACKING)
    public boolean insertResi(Resi resi) {
        String sql = "INSERT INTO resi (no_resi, pengiriman, status, admin_id, tanggal) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, resi.getNoResi());
            pstmt.setString(2, resi.getPengiriman());
            pstmt.setString(3, resi.getStatus());
            pstmt.setInt(4, resi.getAdminId());
            pstmt.setDate(5, Date.valueOf(resi.getTanggal()));

            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Resi berhasil ditambahkan.");
            return rowsAffected > 0;
        } catch (SQLException e) {
//            System.err.println("Error inserting resi: " + e.getMessage());
            System.out.println("Error insert ada data yang kosong.");
            return false;
        }
    }

    // READ - Cek apakah resi sudah ada (untuk validasi duplicate)
    public boolean isResiExistsPacking(String noResi) {
        String sql = "SELECT COUNT(*) FROM resi WHERE no_resi = ? AND status = 'packing'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking resi existence: " + e.getMessage());
        }

        return false;
    }

    // READ - Cek apakah resi sudah ada (untuk validasi duplicate)
    public boolean isResiExistsPickUp(String noResi) {
        String sql = "SELECT COUNT(*) FROM resi WHERE no_resi = ? AND status = 'pickup'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking resi existence: " + e.getMessage());
        }

        return false;
    }

    // READ - Cek apakah resi sudah ada (untuk validasi duplicate)
    public boolean isResiExistsCancel(String noResi) {
        String sql = "SELECT COUNT(*) FROM resi WHERE no_resi = ? AND status = 'cancel'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking resi existence: " + e.getMessage());
        }

        return false;
    }

    // READ - Cek apakah resi sudah ada (untuk validasi duplicate)
    public boolean isResiExistsResiRetur(String noResi) {
        String sql = "SELECT COUNT(*) FROM resi WHERE no_resi = ? AND status = 'retur_resi'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking resi existence: " + e.getMessage());
        }

        return false;
    }

    // READ - Cek apakah resi sudah ada (untuk validasi duplicate)
    public boolean isResiExistsPaketRetur(String noResi) {
        String sql = "SELECT COUNT(*) FROM resi WHERE no_resi = ? AND status = 'retur_paket'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking resi existence: " + e.getMessage());
        }

        return false;
    }

    /**
     * Validasi apakah resi bisa diproses ke tahap resi_retur. Hanya resi dengan
     * status 'pickup' yang diperbolehkan.
     *
     * @param noResi Nomor resi yang akan divalidasi
     * @return true jika resi valid dan statusnya adalah 'pickup'
     */
    public boolean isValidForPickUp(String noResi) {
        String sql = "SELECT status FROM resi WHERE no_resi = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                return "packing".equalsIgnoreCase(status);
            }
        } catch (SQLException e) {
            System.err.println("Error validating resi for resi_retur: " + e.getMessage());
        }

        return false;
    }

    public boolean isValidForCancel(String noResi) {
        String sql = "SELECT status FROM resi WHERE no_resi = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                return "packing".equalsIgnoreCase(status) || "pickup".equalsIgnoreCase(status);
            }
        } catch (SQLException e) {
            System.err.println("Error validating resi for resi_retur: " + e.getMessage());
        }

        return false;
    }

    /**
     * Validasi apakah resi bisa diproses ke tahap resi_retur. Hanya resi dengan
     * status 'pickup' yang diperbolehkan.
     *
     * @param noResi Nomor resi yang akan divalidasi
     * @return true jika resi valid dan statusnya adalah 'pickup'
     */
    public boolean isValidForResiRetur(String noResi) {
        String sql = "SELECT status FROM resi WHERE no_resi = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                return "pickup".equalsIgnoreCase(status);
            }
        } catch (SQLException e) {
            System.err.println("Error validating resi for resi_retur: " + e.getMessage());
        }

        return false;
    }

    /**
     * Validasi apakah resi valid untuk diproses ke tahap retur_paket. Hanya
     * resi yang memiliki status 'resi_retur' yang boleh diproses.
     *
     * @param noResi Nomor resi yang akan divalidasi
     * @return true jika resi valid dan statusnya adalah 'resi_retur'
     */
    public boolean isValidForReturPaket(String noResi) {
        String sql = "SELECT status FROM resi WHERE no_resi = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                return "retur_resi".equalsIgnoreCase(status);
            }

        } catch (SQLException e) {
            System.err.println("Error validating resi status: " + e.getMessage());
        }

        return false;
    }

    public List<Resi> getResiByFilter(String status, String pengiriman, LocalDate startDate, LocalDate endDate, Integer adminId) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT r.id, r.no_resi, r.pengiriman, r.status, r.admin_id, ");
        sql.append("a.nama_admin AS admin_nama, r.tanggal, r.created_at, r.updated_at ");
        sql.append("FROM resi r JOIN admins a ON r.admin_id = a.id WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (status != null && !status.equalsIgnoreCase("semua")) {
            if (status.equalsIgnoreCase("Resi Retur")) {
                sql.append("AND r.status = ? ");
                params.add("retur_resi");
            } else if (status.equalsIgnoreCase("Paket Retur")) {
                sql.append("AND r.status = ? ");
                params.add("retur_paket");
            } else if (status.equalsIgnoreCase("Pick Up")) {
                sql.append("AND r.status = ? ");
                params.add("pickup");
            } else {
                sql.append("AND r.status = ? ");
                params.add(status);
            }
        }

        if (pengiriman != null && !pengiriman.equalsIgnoreCase("semua")) {
            sql.append("AND r.pengiriman = ? ");
            params.add(pengiriman);
        }

        if (startDate != null && endDate != null) {
            sql.append("AND r.tanggal BETWEEN ? AND ? ");
            params.add(Date.valueOf(startDate));
            params.add(Date.valueOf(endDate));
        }

        if (adminId != null) {
            sql.append("AND r.admin_id = ? ");
            params.add(adminId);
        }

        sql.append("ORDER BY r.updated_at DESC");

        List<Resi> resiList = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Resi resi = new Resi();
                resi.setId(rs.getInt("id"));
                resi.setNoResi(rs.getString("no_resi"));
                resi.setPengiriman(rs.getString("pengiriman"));
                resi.setStatus(rs.getString("status"));
                resi.setAdminId(rs.getInt("admin_id"));
                resi.setAdminNama(rs.getString("admin_nama"));
                resi.setTanggal(rs.getDate("tanggal").toLocalDate());
                resi.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                resi.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

                resiList.add(resi);
            }

        } catch (SQLException e) {
            System.err.println("Error getting resi by filters: " + e.getMessage());
        }

        return resiList;
    }

    // READ - Search resi by nomor
    public Resi searchResiByNomor(String noResi, String status) {
        String sql = "SELECT r.no_resi, r.pengiriman, r.status, r.admin_id, a.nama as admin_nama, "
                + "r.tanggal, r.created_at, r.updated_at "
                + "FROM resi r JOIN admin a ON r.admin_id = a.id WHERE r.no_resi = ? AND r.status = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);
            pstmt.setString(2, status);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Resi resi = new Resi();
                resi.setNoResi(rs.getString("no_resi"));
                resi.setPengiriman(rs.getString("pengiriman"));
                resi.setStatus(rs.getString("status"));
                resi.setAdminId(rs.getInt("admin_id"));
                resi.setAdminNama(rs.getString("admin_nama"));
                resi.setTanggal(rs.getDate("tanggal").toLocalDate());
                resi.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                resi.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

                return resi;
            }

        } catch (SQLException e) {
            System.err.println("Error searching resi: " + e.getMessage());
        }

        return null;
    }

    // UPDATE - Update status resi (untuk perpindahan antar halaman)
    public boolean updateResiStatus(String noResi, String newStatus, int idAdmin) {
        String sql = "UPDATE resi SET status = ?, admin_id = ? WHERE no_resi = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, idAdmin);
            pstmt.setString(3, noResi);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating resi status (PACKING): " + e.getMessage());
            return false;
        }
    }

    // DELETE - Hapus resi
    public boolean deleteResi(String noResi) {
        String sql = "DELETE FROM resi WHERE no_resi = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, noResi);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting resi: " + e.getMessage());
            return false;
        }
    }

    // DASHBOARD - Get statistics
    public DashboardStats getDashboardStats(LocalDate startDate, LocalDate endDate, String pengiriman) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append(" (SELECT COUNT(*) FROM resi) AS all_scan, ");  // Ambil semua data tanpa filter
        sql.append(" SUM(CASE WHEN status = 'packing' THEN 1 ELSE 0 END) AS packing, ");
        sql.append(" SUM(CASE WHEN status = 'pickup' THEN 1 ELSE 0 END) AS pickup, ");
        sql.append(" SUM(CASE WHEN status IN ('retur_resi', 'retur_paket') THEN 1 ELSE 0 END) AS retur, ");
        sql.append(" SUM(CASE WHEN status = 'cancel' THEN 1 ELSE 0 END) AS cancel ");
        sql.append(" FROM resi WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (startDate != null && endDate != null) {
            sql.append(" AND tanggal BETWEEN ? AND ? ");
            params.add(Date.valueOf(startDate));
            params.add(Date.valueOf(endDate));
        } else if (startDate != null) {
            sql.append(" AND tanggal = ? ");
            params.add(Date.valueOf(startDate));
        }

        if (pengiriman != null && !pengiriman.equalsIgnoreCase("semua")) {
            sql.append(" AND pengiriman = ? ");
            params.add(pengiriman);
        }

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new DashboardStats(
                        rs.getInt("all_scan"), // Tidak terfilter
                        rs.getInt("packing"), // Terfilter
                        rs.getInt("pickup"),
                        rs.getInt("retur"),
                        rs.getInt("cancel")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error getting dashboard stats: " + e.getMessage());
        }

        return new DashboardStats(0, 0, 0, 0, 0);
    }

    // PICKUP VALIDATION - Cek kelengkapan resi untuk pickup
    public PickupValidationResult validatePickup(String pengiriman, LocalDate tanggal) {
        // Hitung total resi yang harus di-pickup
        String countSql = "SELECT COUNT(*) FROM resi WHERE pengiriman = ? AND tanggal = ? AND status = 'packing'";

        // Hitung resi yang sudah di-scan untuk pickup
        String scannedSql = "SELECT COUNT(*) FROM resi WHERE pengiriman = ? AND tanggal = ? AND status = 'pickup'";

        try (Connection conn = DatabaseConnection.getConnection()) {

            int totalResi = 0;
            try (PreparedStatement pstmt = conn.prepareStatement(countSql)) {
                pstmt.setString(1, pengiriman);
                pstmt.setDate(2, Date.valueOf(tanggal));
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    totalResi = rs.getInt(1);
                }
            }

            int scannedResi = 0;
            try (PreparedStatement pstmt = conn.prepareStatement(scannedSql)) {
                pstmt.setString(1, pengiriman);
                pstmt.setDate(2, Date.valueOf(tanggal));
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    scannedResi = rs.getInt(1);
                }
            }

            boolean isComplete = totalResi > 0 && totalResi == scannedResi;
            return new PickupValidationResult(totalResi, scannedResi, isComplete);

        } catch (SQLException e) {
            System.err.println("Error validating pickup: " + e.getMessage());
            return new PickupValidationResult(0, 0, false);
        }
    }

    public static void hapusSeluruhDataTerpilih(JTable table) {
        int modelCol = table.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = table.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        List<String> resiTerhapus = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = table.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) table.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = table.getValueAt(i, resiCol);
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
                for (int i = table.getRowCount() - 1; i >= 0; i--) {
                    Boolean selected = (Boolean) table.getValueAt(i, modelCol);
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

    public static void hapusDataReturSeluruhDataTerpilih(JTable table, String status) {
        int modelCol = table.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = table.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        List<String> resiTerhapus = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = table.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) table.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = table.getValueAt(i, resiCol);
                if (noResiObj != null) {
                    resiTerhapus.add(noResiObj.toString());
                }
            }
        }

        if (status.equalsIgnoreCase("Resi retur")) {
            status = "retur_resi";
        } else if (status.equalsIgnoreCase("Paket retur")) {
            status = "retur_paket";
        }
        {
            if (!resiTerhapus.isEmpty()) {
                try (Connection conn = DatabaseConnection.getConnection()) {
                    String sql = "DELETE FROM resi WHERE no_resi = ? AND status = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);

                    for (String noResi : resiTerhapus) {
                        stmt.setString(1, noResi);
                        stmt.setString(2, status);
                        stmt.executeUpdate();
                    }

                    // Hapus dari model tabel setelah sukses delete DB
                    for (int i = table.getRowCount() - 1; i >= 0; i--) {
                        Boolean selected = (Boolean) table.getValueAt(i, modelCol);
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
    }

    public static void cancelSeluruhDataTerpilih(JTable table, String status) {
        int modelCol = table.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = table.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        List<String> resiTercancel = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = table.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) table.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = table.getValueAt(i, resiCol);
                if (noResiObj != null) {
                    resiTercancel.add(noResiObj.toString());
                }
            }
        }

        // Hapus dari database
        if (!resiTercancel.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE resi SET status = ? WHERE no_resi = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);

                for (String noResi : resiTercancel) {
                    stmt.setString(1, status);
                    stmt.setString(2, noResi);
                    stmt.executeUpdate();
                }

                // Hapus dari model tabel setelah sukses delete DB
                for (int i = table.getRowCount() - 1; i >= 0; i--) {
                    Boolean selected = (Boolean) table.getValueAt(i, modelCol);
                    if (Boolean.TRUE.equals(selected)) {
                        model.removeRow(i);
                    }
                }

                System.out.println("Berhasil cancel " + resiTercancel.size() + " data.");

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void packingSeluruhDataTerpilih(JTable table, String status) {
        int modelCol = table.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = table.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        List<String> resiTerpacking = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = table.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) table.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = table.getValueAt(i, resiCol);
                if (noResiObj != null) {
                    resiTerpacking.add(noResiObj.toString());
                }
            }
        }

        // Hapus dari database
        if (!resiTerpacking.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE resi SET status = ? WHERE no_resi = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);

                for (String noResi : resiTerpacking) {
                    stmt.setString(1, status);
                    stmt.setString(2, noResi);
                    stmt.executeUpdate();
                }

                // Hapus dari model tabel setelah sukses delete DB
                for (int i = table.getRowCount() - 1; i >= 0; i--) {
                    Boolean selected = (Boolean) table.getValueAt(i, modelCol);
                    if (Boolean.TRUE.equals(selected)) {
                        model.removeRow(i);
                    }
                }

                System.out.println("Berhasil packing " + resiTerpacking.size() + " data.");

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void pickupSeluruhDataTerpilih(JTable table, String status) {
        int modelCol = table.convertColumnIndexToModel(0); // kolom checkbox
        int resiCol = table.convertColumnIndexToModel(2);  // kolom no_resi
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        List<String> resiTerpickup = new ArrayList<>();

        // Ambil daftar no_resi yang dipilih
        for (int i = table.getRowCount() - 1; i >= 0; i--) {
            Boolean selected = (Boolean) table.getValueAt(i, modelCol);
            if (Boolean.TRUE.equals(selected)) {
                Object noResiObj = table.getValueAt(i, resiCol);
                if (noResiObj != null) {
                    resiTerpickup.add(noResiObj.toString());
                }
            }
        }

        // Hapus dari database
        if (!resiTerpickup.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE resi SET status = ? WHERE no_resi = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);

                for (String noResi : resiTerpickup) {
                    stmt.setString(1, status);
                    stmt.setString(2, noResi);
                    stmt.executeUpdate();
                }

                // Hapus dari model tabel setelah sukses delete DB
                for (int i = table.getRowCount() - 1; i >= 0; i--) {
                    Boolean selected = (Boolean) table.getValueAt(i, modelCol);
                    if (Boolean.TRUE.equals(selected)) {
                        model.removeRow(i);
                    }
                }

                System.out.println("Berhasil pick up " + resiTerpickup.size() + " data.");

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

}
