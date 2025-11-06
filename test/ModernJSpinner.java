
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicSpinnerUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern JSpinner with custom UI Compatible with NetBeans GUI Builder - drag
 * and drop ready
 */
public class ModernJSpinner extends JSpinner {

    private Color backgroundColor = new Color(245, 245, 245);
    private Color borderColor = new Color(220, 220, 220);
    private Color buttonColor = new Color(52, 152, 219);
    private Color buttonHoverColor = new Color(41, 128, 185);
    private Color textColor = Color.BLACK;
    private int cornerRadius = 8;
    private boolean isHovered = false;

    public ModernJSpinner() {
        super();
        initializeComponent();
    }

    public ModernJSpinner(SpinnerModel model) {
        super(model);
        initializeComponent();
    }

    private void initializeComponent() {
        setUI(new ModernSpinnerUI());
        setBorder(new ModernBorder());
        setOpaque(false);

        // Set default font
        setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Add mouse listener for hover effect
        addMouseListener(new MouseAdapter() {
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

        // Background
        g2.setColor(backgroundColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

        // Border
        if (isHovered) {
            g2.setColor(buttonColor);
            g2.setStroke(new BasicStroke(2f));
        } else {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
        }
        g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, cornerRadius, cornerRadius));

        g2.dispose();
        super.paintComponent(g);
    }

    // Custom UI class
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
                textField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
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

    // Custom arrow button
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
                // Up arrow
                g2.drawLine(centerX - arrowSize, centerY + 2, centerX, centerY - 2);
                g2.drawLine(centerX, centerY - 2, centerX + arrowSize, centerY + 2);
            } else {
                // Down arrow
                g2.drawLine(centerX - arrowSize, centerY - 2, centerX, centerY + 2);
                g2.drawLine(centerX, centerY + 2, centerX + arrowSize, centerY - 2);
            }

            g2.dispose();
        }
    }

    // Custom border
    private class ModernBorder extends AbstractBorder {

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            // Border is painted in paintComponent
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

    // Getter and Setter methods for customization
    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public Color getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public Color getButtonColor() {
        return buttonColor;
    }

    public void setButtonColor(Color buttonColor) {
        this.buttonColor = buttonColor;
        repaint();
    }

    public Color getButtonHoverColor() {
        return buttonHoverColor;
    }

    public void setButtonHoverColor(Color buttonHoverColor) {
        this.buttonHoverColor = buttonHoverColor;
        repaint();
    }

    public Color getTextColor() {
        return textColor;
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        // Update editor text color
        JComponent editor = getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) editor).getTextField().setForeground(textColor);
        }
        repaint();
    }

    public int getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
}
