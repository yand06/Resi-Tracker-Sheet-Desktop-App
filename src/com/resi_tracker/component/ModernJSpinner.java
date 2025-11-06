package com.resi_tracker.component;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicSpinnerUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernJSpinner extends JSpinner {

    private Color backgroundColor = new Color(245, 245, 245);
    private Color borderColor = new Color(220, 220, 220);
    private Color buttonColor = new Color(46, 204, 113);
    private Color buttonHoverColor = new Color(39, 174, 96);
    private Color textColor = Color.BLACK;
    private int cornerRadius = 8;
    private boolean isHovered = false;

    public ModernJSpinner() {
        super();
        initializeComponent();
    }

    private void initializeComponent() {
        setPreferredSize(new Dimension(120, 35));
        setUI(new ModernSpinnerUI());
        setBorder(new ModernBorder());
        setOpaque(false);
        setFont(new Font("SansSerif", Font.BOLD, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Gambar isi default terlebih dahulu

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background
        g2.setColor(backgroundColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

        // Border
        g2.setColor(isHovered ? buttonColor : borderColor);
        g2.setStroke(new BasicStroke(isHovered ? 2f : 1f));
        g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));

        g2.dispose();
    }

    private class ModernSpinnerUI extends BasicSpinnerUI {

        @Override
        protected Component createNextButton() {
            Component c = new ModernArrowButton(SwingConstants.NORTH);
            c.setName("Spinner.nextButton");
            installNextButtonListeners(c);
            return c;
        }

        @Override
        protected Component createPreviousButton() {
            Component c = new ModernArrowButton(SwingConstants.SOUTH);
            c.setName("Spinner.previousButton");
            installPreviousButtonListeners(c);
            return c;
        }

        @Override
        protected JComponent createEditor() {
            JComponent editor = super.createEditor();
            editor.setOpaque(false);

            if (editor instanceof JSpinner.DefaultEditor) {
                JSpinner.DefaultEditor defaultEditor = (JSpinner.DefaultEditor) editor;
                JFormattedTextField textField = defaultEditor.getTextField();
                textField.setOpaque(false);
                textField.setBorder(null); // Hapus kotak border
                textField.setBackground(new Color(0, 0, 0, 0));
                textField.setFont(getFont());
                textField.setForeground(textColor);
                textField.setHorizontalAlignment(JTextField.CENTER);
            }

            return editor;
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            c.setOpaque(false);
        }
    }

    private class ModernArrowButton extends JButton {

        private final int direction;
        private boolean isPressed = false;
        private boolean isHovered = false;

        public ModernArrowButton(int direction) {
            this.direction = direction;
            setPreferredSize(new Dimension(20, 15));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    repaint();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background
            Color bgColor = backgroundColor;
            if (isPressed) {
                bgColor = buttonHoverColor;
            } else if (isHovered) {
                bgColor = buttonColor;
            }

            g2.setColor(bgColor);
            if (direction == SwingConstants.NORTH) {
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h + cornerRadius / 2, cornerRadius, cornerRadius));
            } else {
                g2.fill(new RoundRectangle2D.Float(0, -cornerRadius / 2, w, h + cornerRadius / 2, cornerRadius, cornerRadius));
            }

            // Arrow
            g2.setColor(isPressed || isHovered ? Color.WHITE : buttonColor);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int centerX = w / 2;
            int centerY = h / 2;
            int arrowSize = 4;

            if (direction == SwingConstants.NORTH) {
                g2.drawLine(centerX - arrowSize, centerY + 2, centerX, centerY - 2);
                g2.drawLine(centerX, centerY - 2, centerX + arrowSize, centerY + 2);
            } else {
                g2.drawLine(centerX - arrowSize, centerY - 2, centerX, centerY + 2);
                g2.drawLine(centerX, centerY + 2, centerX + arrowSize, centerY - 2);
            }

            g2.dispose();
        }
    }

    private class ModernBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            // Custom border ditangani di paintComponent
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    // === Public Setters & Getters ===
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setButtonColor(Color buttonColor) {
        this.buttonColor = buttonColor;
        repaint();
    }

    public void setButtonHoverColor(Color buttonHoverColor) {
        this.buttonHoverColor = buttonHoverColor;
        repaint();
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        if (getEditor() instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) getEditor()).getTextField().setForeground(textColor);
        }
        repaint();
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
}
