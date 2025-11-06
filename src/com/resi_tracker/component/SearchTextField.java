package com.resi_tracker.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class SearchTextField extends JPanel {

    private final JTextField textField;
    private final JLabel searchIcon;
    private static final int RADIUS = 10;
    private javax.swing.event.DocumentListener externalTypingListener;

    public SearchTextField() {
        setBackground(new Color(0, 0, 0, 0));
        setLayout(new BorderLayout());
        setOpaque(false);
//        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        setPreferredSize(new Dimension(250, 36));

        textField = new JTextField("Cari");
        textField.setBorder(new EmptyBorder(5, 10, 5, 5));
        textField.setForeground(Color.GRAY);
        textField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        textField.setOpaque(false);
        textField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                triggerTypingSearch();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                triggerTypingSearch();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                triggerTypingSearch();
            }
        });

        // Placeholder logic
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals("Cari")) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().trim().isEmpty()) {
                    textField.setText("Cari");
                    textField.setForeground(Color.GRAY);
                }
            }
        });

        // Load search icon from resources
        ImageIcon icon = new ImageIcon(getClass().getResource("/com/resi_tracker/image/search.png"));
        Image scaledImg = icon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
        searchIcon = new JLabel(new ImageIcon(scaledImg));
        searchIcon.setBorder(new EmptyBorder(0, 0, 0, 10));
        searchIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Search action on click
        searchIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performSearch();
            }
        });

        // Enter key triggers search
        textField.addActionListener(e -> performSearch());

        add(textField, BorderLayout.CENTER);
        add(searchIcon, BorderLayout.EAST);
    }

    private void triggerTypingSearch() {
        if (externalTypingListener != null) {
            externalTypingListener.insertUpdate(null); // Trigger dari luar
        }
    }

    public void setTypingSearchListener(javax.swing.event.DocumentListener listener) {
        this.externalTypingListener = listener;
    }

    private void performSearch() {
        String query = textField.getText().trim();
        if (!query.isEmpty() && !query.equals("Cari")) {
        }
    }

    public String getSearchText() {
        String txt = textField.getText().trim();
        return txt.equals("Cari") ? "" : txt;
    }

    public void clearSearch() {
        textField.setText("Cari");
        textField.setForeground(Color.GRAY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Gambar background putih dengan sudut membulat
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);

        // Gambar border abu-abu
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);

        g2.dispose();

        // Jangan lupakan super, agar komponen anak dirender dengan benar
        super.paintComponent(g);
    }

    @Override
    public boolean isOpaque() {
        return false;
    }
}
