package com.resi_tracker.dao;

import com.resi_tracker.config.DatabaseConnection;
import com.resi_tracker.view.Packing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComboBox;

public class DataAdmin {

    public static void loadDataAdmin(JComboBox cbb) {
        try {
            cbb.removeAllItems();
            cbb.addItem("   ");

            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT nama_admin FROM admins ORDER BY id ASC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                cbb.addItem(rs.getString("nama_admin"));
            }

            rs.close();
            ps.close();
        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public static void loadDataAdminForReport(JComboBox cbb) {
        try {
            cbb.removeAllItems();
            cbb.addItem("Semua");

            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT nama_admin FROM admins ORDER BY id ASC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                cbb.addItem(rs.getString("nama_admin"));
            }

            rs.close();
            ps.close();
        } catch (SQLException ex) {
            Logger.getLogger(Packing.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public static void insert(String namaAdmin) {
        try {
            if (namaAdmin != null && !namaAdmin.trim().isEmpty()) {
                if (!cekDuplikasiAdmin(namaAdmin)) {
                    Connection conn = DatabaseConnection.getConnection();
                    String sql = "INSERT INTO admins (nama_admin) VALUES (?)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, namaAdmin.trim());
                    ps.executeUpdate();
                    ps.close();
                } else {
                    System.out.println("Admin dengan nama tersebut sudah ada.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Mengecek apakah nama admin sudah ada di database.
     *
     * @param namaAdmin nama admin yang ingin dicek
     * @return true jika nama sudah ada, false jika belum
     */
    public static boolean cekDuplikasiAdmin(String namaAdmin) {
        boolean isDuplicate = false;
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT COUNT(*) FROM admins WHERE LOWER(nama_admin) = LOWER(?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, namaAdmin.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                isDuplicate = true;
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return isDuplicate;
    }
}
