
import javax.swing.*;
import java.awt.*;

public class SpinnerExample extends JFrame {

    public SpinnerExample() {
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Modern JSpinner Example");
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Background
        getContentPane().setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("Modern JSpinner Examples");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 30, 20);
        add(titleLabel, gbc);

        // Default Spinner
        JLabel label1 = new JLabel("Default:");
        label1.setFont(new Font("SansSerif", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 20, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        add(label1, gbc);

        ModernJSpinner spinner1 = new ModernJSpinner();
        spinner1.setPreferredSize(new Dimension(120, 35));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 10, 20);
        add(spinner1, gbc);

        // Custom Colors
        JLabel label2 = new JLabel("Custom Colors:");
        label2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 20, 10, 10);
        add(label2, gbc);

        ModernJSpinner spinner2 = new ModernJSpinner();
        spinner2.setPreferredSize(new Dimension(120, 35));
        spinner2.setBackgroundColor(new Color(236, 240, 241));
        spinner2.setButtonColor(new Color(155, 89, 182));
        spinner2.setButtonHoverColor(new Color(142, 68, 173));
        spinner2.setBorderColor(new Color(189, 195, 199));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 10, 20);
        add(spinner2, gbc);

        // With Range
        JLabel label3 = new JLabel("Range (0-100):");
        label3.setFont(new Font("SansSerif", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.insets = new Insets(10, 20, 10, 10);
        add(label3, gbc);

        ModernJSpinner spinner3 = new ModernJSpinner(new SpinnerNumberModel(100, 0, 100, 1));
        spinner3.setPreferredSize(new Dimension(120, 35));
        spinner3.setButtonColor(new Color(46, 204, 113));
        spinner3.setButtonHoverColor(new Color(39, 174, 96));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(10, 10, 10, 20);
        add(spinner3, gbc);

        // Different Corner Radius
        JLabel label4 = new JLabel("Rounded:");
        label4.setFont(new Font("SansSerif", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 20, 20, 10);
        add(label4, gbc);

        ModernJSpinner spinner4 = new ModernJSpinner();
        spinner4.setPreferredSize(new Dimension(120, 35));
        spinner4.setCornerRadius(18);
        spinner4.setButtonColor(new Color(230, 126, 34));
        spinner4.setButtonHoverColor(new Color(211, 84, 0));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 10, 20, 20);
        add(spinner4, gbc);

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new SpinnerExample().setVisible(true);
        });
    }
}
