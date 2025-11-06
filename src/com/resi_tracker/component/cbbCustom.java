package com.resi_tracker.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.text.DefaultCaret;

/**
 *
 * @author YAND_LAAWE
 * @param <E>
 */
public class cbbCustom<E> extends JComboBox<E> {

    public cbbCustom() {
        setOpaque(false);
        setBackground(Color.WHITE); // Ubah background menjadi putih
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        setForeground(Color.BLACK);
        setFont(new Font("Sans Serif", Font.PLAIN, 16));
        setBorder(new RoundedBorder(10));

        setUI(new CustomComboBoxUI());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Gambar background putih dengan rounded corners
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));

        g2.dispose();
        super.paintComponent(g);
    }

    private class CustomComboBoxUI extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton() {
                @Override
                public void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(4, 156, 76));

                    int w = getWidth();
                    int h = getHeight();
                    int arrowSize = 10;
                    int x = w / 2 - arrowSize / 2;
                    int y = h / 2 - arrowSize / 4;

                    int[] xPoints = {x, x + arrowSize, x + arrowSize / 2};
                    int[] yPoints = {y, y, y + arrowSize / 2};
                    g2.fillPolygon(xPoints, yPoints, 3);

                    g2.dispose();
                }

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(20, 20);
                }
            };
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            button.setOpaque(false);
            return button;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            // Tidak menggambar background untuk area value
        }
    }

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
