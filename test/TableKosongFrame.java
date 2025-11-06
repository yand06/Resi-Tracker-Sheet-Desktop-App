
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TableKosongFrame extends JFrame {

    public TableKosongFrame() {
        setTitle("Contoh JTable Kosong dengan Label");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        // Model kosong (tidak ada baris data)
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"No", "Nama", "Alamat"}, 0
        );

        // Gunakan custom JTable
        EmptyAwareTable table = new EmptyAwareTable();
        table.setModel(model);
        table.setEmptyText("Tidak ditemukan data yang cocok");
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TableKosongFrame().setVisible(true);
        });
    }
}

// Class JTable kustom
class EmptyAwareTable extends JTable {

    private String emptyText = "";

    public void setEmptyText(String emptyText) {
        this.emptyText = emptyText;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getRowCount() == 0) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g2.setColor(Color.BLACK);
            FontMetrics fm = g.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(emptyText)) / 2;
            int y = getHeight() / 2;
            g2.drawString(emptyText, x, y);
        }
    }
}
