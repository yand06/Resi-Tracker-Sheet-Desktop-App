package com.resi_tracker.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Resi {

    private int id;
    private String noResi;
    private String pengiriman;
    private String status;
    private int adminId;
    private String adminNama; // untuk join dengan tabel admin
    private LocalDate tanggal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public Resi() {
    }

    public Resi(String noResi, String pengiriman, String status, int adminId, LocalDate tanggal) {
        this.noResi = noResi;
        this.pengiriman = pengiriman;
        this.status = status;
        this.adminId = adminId;
        this.tanggal = tanggal;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoResi() {
        return noResi;
    }

    public void setNoResi(String noResi) {
        this.noResi = noResi;
    }

    public String getPengiriman() {
        return pengiriman;
    }

    public void setPengiriman(String pengiriman) {
        this.pengiriman = pengiriman;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getAdminNama() {
        return adminNama;
    }

    public void setAdminNama(String adminNama) {
        this.adminNama = adminNama;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getCreatedAtAsTimestamp() {
        return createdAt != null ? Timestamp.valueOf(createdAt) : null;
    }

    public Timestamp getUpdatedAtAsTimestamp() {
        return updatedAt != null ? Timestamp.valueOf(updatedAt) : null;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
