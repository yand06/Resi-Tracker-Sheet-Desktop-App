package com.resi_tracker.component;

import com.resi_tracker.model.Resi;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

public class ExcelExporter {

    /**
     * Export filtered Resi data to Excel file
     *
     * @param resiList List of Resi objects
     * @param filePath Lokasi dan nama file tujuan (harus .xlsx)
     * @param fullExport true untuk semua data, false hanya halaman aktif
     * @param currentPage halaman aktif (hanya digunakan jika fullExport =
     * false)
     * @param rowsPerPage jumlah baris per halaman
     */
    public static void exportToExcel(List<Resi> resiList, String filePath, boolean fullExport, int currentPage, int rowsPerPage) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Laporan Resi");

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        // Header
        String[] columns = {"No", "Nomor Resi", "Proses", "Pengiriman Ke", "Scan At", "Scanned By"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
        }

        // Data yang akan diekspor
        List<Resi> dataToExport;
        if (fullExport) {
            dataToExport = resiList;
        } else {
            int totalData = resiList.size();
            int startIndex = (currentPage - 1) * rowsPerPage;
            int endIndex = Math.min(startIndex + rowsPerPage, totalData);
            dataToExport = resiList.subList(startIndex, endIndex);
        }

        // Isi Data
        int rowNum = 1;
        int no = 1;
        for (Resi resi : dataToExport) {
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
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(no++);
            row.createCell(1).setCellValue(resi.getNoResi());
//            row.createCell(2).setCellValue(capitalizeEachWord(status).replace("_", " "));
            row.createCell(2).setCellValue(statusFormatted);
            row.createCell(3).setCellValue(pengiriman);
            row.createCell(4).setCellValue(resi.getUpdatedAt() != null ? sdf.format(java.sql.Timestamp.valueOf(resi.getUpdatedAt())) : "");
            row.createCell(5).setCellValue(resi.getAdminNama());
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        try (FileOutputStream out = new FileOutputStream(filePath)) {
            workbook.write(out);
            System.out.println("✅ Data berhasil diekspor ke Excel: " + filePath);

            // Buka file setelah disimpan
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(new File(filePath));
            }

        } catch (IOException e) {
            System.err.println("❌ Gagal menulis ke file Excel: " + e.getMessage());
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                System.err.println("❌ Gagal menutup workbook: " + e.getMessage());
            }
        }
    }

    private static String capitalizeEachWord(String input) {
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
}
