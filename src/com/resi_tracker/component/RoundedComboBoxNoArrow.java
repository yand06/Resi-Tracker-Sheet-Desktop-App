package com.resi_tracker.component;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class RoundedComboBoxNoArrow {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("JComboBox Custom");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new FlowLayout());

            String[] items = {"Rohman", "Andi", "Budi"};
            JComboBox<String> comboBox = new JComboBox<>(items);

            // Hilangkan panah dropdown
            comboBox.setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    JButton button = new JButton();
                    button.setVisible(false); // tidak ditampilkan
                    button.setPreferredSize(new Dimension(0, 0));
                    return button;
                }
            });

            // Tambahkan border dengan sudut membulat
            comboBox.setBorder(new RoundedBorder(10)); // radius = 10
            comboBox.setBackground(Color.WHITE);
            comboBox.setOpaque(false);

            frame.add(comboBox);
            frame.setSize(300, 100);
            frame.setVisible(true);
        });
    }

    // Kelas Border dengan sudut membulat
    static class RoundedBorder extends LineBorder {

        private final int radius;

        public RoundedBorder(int radius) {
            super(Color.GRAY, 1, true);
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(this.thickness + 4, this.thickness + 8, this.thickness + 4, this.thickness + 8);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(lineColor);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
    }
}
