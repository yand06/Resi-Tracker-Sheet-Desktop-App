package com.resi_tracker.service;

import com.resi_tracker.main.Dashboard;
import com.resi_tracker.model.Resi;
import java.awt.Image;
import java.io.IOException;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class ReportPrinter {

    public void printFilteredResi(List<Resi> data) {
        Dashboard d = new Dashboard();
        if (data == null || data.isEmpty()) {
            JOptionPane.showMessageDialog(d, "Tidak ada data untuk dicetak!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            InputStream logoStream = getClass().getResourceAsStream("/com/resi_tracker/image/Logo_Cop_Surat.png");
            Image logoImage = ImageIO.read(logoStream);
            if (logoImage == null) {
                JOptionPane.showMessageDialog(null, "File gambar tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            InputStream reportStream = getClass().getResourceAsStream("/com/resi_tracker/report/ResiReport.jasper");
            if (reportStream == null) {
                System.out.println("File laporan (.jasper) tidak ditemukan!");
                return;
            }

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(reportStream);
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("logoPath", logoImage);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            JasperViewer viewer = new JasperViewer(jasperPrint, false);
            viewer.setTitle("Laporan Resi");
            viewer.setVisible(true);

        } catch (JRException e) {
            JOptionPane.showMessageDialog(null, "Gagal menampilkan laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (IOException ex) {
            Logger.getLogger(ReportPrinter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
