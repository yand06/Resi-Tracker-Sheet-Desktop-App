package com.resi_tracker.main;

import com.resi_tracker.component.viewController;
import com.resi_tracker.config.DatabaseConnection;
import java.awt.Color;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Date;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import com.resi_tracker.view.Admin;
import com.resi_tracker.view.Cancel;
import com.resi_tracker.view.Laporan;
import com.resi_tracker.view.Packing;
import com.resi_tracker.view.PickUp;
import com.resi_tracker.view.Retur;
import com.resi_tracker.dao.ResiDAO;
import java.time.LocalDate;
import com.resi_tracker.dao.DashboardStats;
import com.resi_tracker.service.CustomDateChooserStyle;
import com.resi_tracker.service.ResizableFrameHelper;
import com.toedter.calendar.JDateChooser;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import static java.awt.Component.CENTER_ALIGNMENT;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class Dashboard extends javax.swing.JFrame {

    viewController control;
    private ResiDAO resiDAO = new ResiDAO();
    private Packing packingPanel;
    private PickUp pickUpPanel;
    private final Dimension defaultSize;
    int X, Y;
    private boolean isMaximized = true;

    public Dashboard() {
        defaultSize = new Dimension(1280, 720);
        initComponents();
        setMinimumSize(defaultSize);
        control = new viewController();
        packingPanel = new Packing();
        pickUpPanel = new PickUp();
        init();
        pack();
    }

    private void init() {
        setBackground(new Color(0, 0, 0, 0));
        makeJDateChooserTransparent(startDate);
        makeJDateChooserTransparent(endDate);
        cmdClose.setCursor(new Cursor(HAND_CURSOR));
        cmdMaximize.setCursor(new Cursor(HAND_CURSOR));
        cmdMinimize.setCursor(new Cursor(HAND_CURSOR));
        System.out.println("Size Main Panel = " + mainPanel.getSize());
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        System.out.println("Resolusi layar: " + screenSize.width + " x " + screenSize.height);
//      1366, 768
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                maximizeWindow();
            }
        });
        startDate.setDate(new Date());
        endDate.setDate(new Date());
        JTextField start = ((JTextField) startDate.getDateEditor().getUiComponent());
        JTextField end = ((JTextField) endDate.getDateEditor().getUiComponent());
        start.setHorizontalAlignment((int) CENTER_ALIGNMENT);
        end.setHorizontalAlignment((int) CENTER_ALIGNMENT);
        startDate.getDateEditor().addPropertyChangeListener("date", evt -> loadDashboardStats());
        endDate.getDateEditor().addPropertyChangeListener("date", evt -> loadDashboardStats());
        cbbPengiriman.addActionListener(e -> loadDashboardStats());
        loadDashboardStats();
        SwingUtilities.invokeLater(() -> {
            updatePanelBackground(sideDashboard);
        });
        com.resi_tracker.component.Panel[] panels = {
            sideDashboard,
            sidePacking,
            sidePickUp,
            sideRetur,
            sideCancel,
            sideLaporan,
            sideAdmin
        };
        control.setCursorPanel(panels);
        new ResizableFrameHelper(this);
    }

    public void switchToPickUp() {
        revalidate();
        repaint();
    }

    private void updatePanelBackground(com.resi_tracker.component.Panel clickPanel) {
        com.resi_tracker.component.Panel[] panels = {
            sideDashboard,
            sidePacking,
            sidePickUp,
            sideRetur,
            sideCancel,
            sideLaporan,
            sideAdmin
        };

        JLabel[] labels = {
            labelDashboard,
            labelPacking,
            labelPickUp,
            labelRetur,
            labelCancel,
            labelLaporan,
            labelAdmin
        };

        JLabel[] icons = {
            iconDashboard,
            iconPacking,
            iconPickUp,
            iconRetur,
            iconCancel,
            iconLaporan,
            iconAdmin
        };

        String[] iconBaseNames = {
            "dashboard",
            "packing",
            "pickup",
            "retur",
            "cancel",
            "laporan",
            "admin"
        };

        Color activePanelColor = new Color(4, 156, 76);
        Color inactivePanelColor = Color.WHITE;
        Color activeTextColor = Color.WHITE;
        Color inactiveTextColor = Color.BLACK;

        for (int i = 0; i < panels.length; i++) {
            boolean isActive = panels[i] == clickPanel;

            if (panels[i] != null) {
                panels[i].setBackground(isActive ? activePanelColor : inactivePanelColor);
            }

            if (labels[i] != null) {
                labels[i].setForeground(isActive ? activeTextColor : inactiveTextColor);
            }

            if (icons[i] != null) {
                String iconPath = "/com/resi_tracker/image/" + iconBaseNames[i] + (isActive ? "_white.png" : "_black.png");
//                System.out.println("Setting icon for: " + iconBaseNames[i] + " -> " + iconPath);
                ImageIcon icon = loadIconSafety(iconPath);
                icons[i].setIcon(icon);
            } else {
                System.err.println("[WARNING] Icon at index " + i + " is null.");
            }
        }
    }

    private ImageIcon loadIconSafety(String path) {
        URL url = getClass().getResource(path);
        if (url != null) {
            return new ImageIcon(url);
        } else {
            System.err.println("[ERROR] Icon not found: " + path);
            return new ImageIcon();
        }
    }

    private void loadDashboardStats() {
        String pengiriman = (String) cbbPengiriman.getSelectedItem();
        LocalDate start = null;
        LocalDate end = null;

        if (startDate.getDate() != null) {
            start = startDate.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }
        if (endDate.getDate() != null) {
            end = endDate.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }

        DashboardStats stats = resiDAO.getDashboardStats(start, end, pengiriman);

        // Update label pada UI
        labelDataAllScan.setText(String.valueOf(stats.getAllScan()));     // All Scan
        labelDataPacking.setText(String.valueOf(stats.getPacking()));     // Packing
        labelDataPickUp.setText(String.valueOf(stats.getPickup()));      // Pickup
        labelDataRetur.setText(String.valueOf(stats.getRetur()));       // Retur
        labelDataCancel.setText(String.valueOf(stats.getCancel()));      // Cancel
    }

    private void maximizeWindow() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        GraphicsConfiguration gc = gd.getDefaultConfiguration();

        Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        Rectangle screenBounds = gc.getBounds();

        int x = screenBounds.x + screenInsets.left;
        int y = screenBounds.y + screenInsets.top;
        int width = screenBounds.width - screenInsets.left - screenInsets.right;
        int height = screenBounds.height - screenInsets.top - screenInsets.bottom;

        setBounds(x, y, width, height);

        // Menambahkan rounded corners pada jendela fullscreen
        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, width, height, 20, 20));
    }

    public void makeJDateChooserTransparent(JDateChooser dateChooser) {
        dateChooser.setOpaque(false);
        dateChooser.setBackground(new Color(0, 0, 0, 0));

        JPanel wrapperPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));

                g2.setColor(Color.GRAY);
                g2.setStroke(new BasicStroke(1));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));

                g2.dispose();
            }
        };

        wrapperPanel.setLayout(new BorderLayout());
        wrapperPanel.setOpaque(false);
        wrapperPanel.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 5));

        Component editor = dateChooser.getDateEditor().getUiComponent();
        editor.setBackground(new Color(0, 0, 0, 0));

        if (editor instanceof JTextField) {
            JTextField textField = (JTextField) editor;
            textField.setOpaque(false);
            textField.setBackground(new Color(0, 0, 0, 0));
            textField.setBorder(BorderFactory.createEmptyBorder());
        }

        JButton calendarButton = dateChooser.getCalendarButton();
        if (calendarButton != null) {
            calendarButton.setOpaque(false);
            calendarButton.setContentAreaFilled(false);
            calendarButton.setBorderPainted(false);
            calendarButton.setFocusPainted(false);

            calendarButton.setPreferredSize(new Dimension(20, 20));
            calendarButton.setIcon(createCalendarIcon());
        }

        dateChooser.setLayout(new BorderLayout());

        wrapperPanel.add(editor, BorderLayout.CENTER);
        wrapperPanel.add(calendarButton, BorderLayout.EAST);

        dateChooser.removeAll();
        dateChooser.add(wrapperPanel, BorderLayout.CENTER);

        dateChooser.setBorder(BorderFactory.createEmptyBorder());

        dateChooser.revalidate();
        dateChooser.repaint();
    }

    private Icon createCalendarIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.GRAY);
                g2.drawRect(x + 2, y + 3, 12, 10);
                g2.drawLine(x + 2, y + 6, x + 14, y + 6);
                g2.drawLine(x + 2, y + 9, x + 14, y + 9);
                g2.drawLine(x + 6, y + 6, x + 6, y + 13);
                g2.drawLine(x + 10, y + 6, x + 10, y + 13);
                g2.drawLine(x + 5, y + 1, x + 5, y + 4);
                g2.drawLine(x + 11, y + 1, x + 11, y + 4);

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    private void clearDateChooserTooltips() {
        JTextField start = (JTextField) startDate.getDateEditor().getUiComponent();
        JTextField end = (JTextField) endDate.getDateEditor().getUiComponent();
        start.setToolTipText(null);
        end.setToolTipText(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidePanel = new com.resi_tracker.component.Panel();
        logoSidePanel = new javax.swing.JLabel();
        appName = new javax.swing.JLabel();
        sideDashboard = new com.resi_tracker.component.Panel();
        iconDashboard = new javax.swing.JLabel();
        labelDashboard = new javax.swing.JLabel();
        sidePacking = new com.resi_tracker.component.Panel();
        iconPacking = new javax.swing.JLabel();
        labelPacking = new javax.swing.JLabel();
        sidePickUp = new com.resi_tracker.component.Panel();
        iconPickUp = new javax.swing.JLabel();
        labelPickUp = new javax.swing.JLabel();
        sideRetur = new com.resi_tracker.component.Panel();
        iconRetur = new javax.swing.JLabel();
        labelRetur = new javax.swing.JLabel();
        sideCancel = new com.resi_tracker.component.Panel();
        iconCancel = new javax.swing.JLabel();
        labelCancel = new javax.swing.JLabel();
        sideLaporan = new com.resi_tracker.component.Panel();
        iconLaporan = new javax.swing.JLabel();
        labelLaporan = new javax.swing.JLabel();
        sideAdmin = new com.resi_tracker.component.Panel();
        iconAdmin = new javax.swing.JLabel();
        labelAdmin = new javax.swing.JLabel();
        appName1 = new javax.swing.JLabel();
        mainPanel = new com.resi_tracker.component.Panel();
        dashboardPanel = new com.resi_tracker.component.Panel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        startDate = CustomDateChooserStyle.createStyledDateChooser();
        endDate = CustomDateChooserStyle.createStyledDateChooser();
        panelAllScan = new com.resi_tracker.component.Panel();
        dashboardAllScan = new javax.swing.JLabel();
        labelDataAllScan = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        panelRetur = new com.resi_tracker.component.Panel();
        dashboardRetur = new javax.swing.JLabel();
        labelDataRetur = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        panelPacking = new com.resi_tracker.component.Panel();
        dashboardPacking = new javax.swing.JLabel();
        labelDataPacking = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        panelCancel = new com.resi_tracker.component.Panel();
        dashboardCancel = new javax.swing.JLabel();
        labelDataCancel = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        panelPickUp = new com.resi_tracker.component.Panel();
        dashboardPickUp = new javax.swing.JLabel();
        labelDataPickUp = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        cbbPengiriman = new com.resi_tracker.component.ComboBoxCustom();
        panelHeader = new com.resi_tracker.component.Panel();
        cmdClose = new javax.swing.JLabel();
        cmdMaximize = new javax.swing.JLabel();
        cmdMinimize = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                formMouseDragged(evt);
            }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                formMousePressed(evt);
            }
        });

        sidePanel.setBackground(new java.awt.Color(255, 255, 255));
        sidePanel.setPreferredSize(new java.awt.Dimension(270, 721));
        sidePanel.setRoundBottomLeft(10);
        sidePanel.setRoundTopLeft(10);
        sidePanel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                sidePanelMouseDragged(evt);
            }
        });
        sidePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                sidePanelMousePressed(evt);
            }
        });

        logoSidePanel.setForeground(new java.awt.Color(51, 51, 51));
        logoSidePanel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        logoSidePanel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Shortcut.png"))); // NOI18N

        appName.setFont(new java.awt.Font("SansSerif", 3, 24)); // NOI18N
        appName.setForeground(new java.awt.Color(51, 51, 51));
        appName.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        appName.setText("Tracker Sheet ");

        sideDashboard.setBackground(new java.awt.Color(4, 156, 76));
        sideDashboard.setRoundBottomLeft(10);
        sideDashboard.setRoundBottomRight(10);
        sideDashboard.setRoundTopLeft(10);
        sideDashboard.setRoundTopRight(10);
        sideDashboard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sideDashboardMouseClicked(evt);
            }
        });

        iconDashboard.setForeground(new java.awt.Color(51, 51, 51));

        labelDashboard.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelDashboard.setForeground(new java.awt.Color(255, 255, 255));
        labelDashboard.setText("Dashboard");

        javax.swing.GroupLayout sideDashboardLayout = new javax.swing.GroupLayout(sideDashboard);
        sideDashboard.setLayout(sideDashboardLayout);
        sideDashboardLayout.setHorizontalGroup(
            sideDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideDashboardLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sideDashboardLayout.setVerticalGroup(
            sideDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sideDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(iconDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        sidePacking.setBackground(new java.awt.Color(255, 255, 255));
        sidePacking.setRoundBottomLeft(10);
        sidePacking.setRoundBottomRight(10);
        sidePacking.setRoundTopLeft(10);
        sidePacking.setRoundTopRight(10);
        sidePacking.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sidePackingMouseClicked(evt);
            }
        });

        iconPacking.setForeground(new java.awt.Color(51, 51, 51));

        labelPacking.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelPacking.setForeground(new java.awt.Color(51, 51, 51));
        labelPacking.setText("Packing");
        labelPacking.setPreferredSize(new java.awt.Dimension(94, 24));

        javax.swing.GroupLayout sidePackingLayout = new javax.swing.GroupLayout(sidePacking);
        sidePacking.setLayout(sidePackingLayout);
        sidePackingLayout.setHorizontalGroup(
            sidePackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidePackingLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconPacking, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelPacking, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sidePackingLayout.setVerticalGroup(
            sidePackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidePackingLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sidePackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(iconPacking, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelPacking, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        sidePickUp.setBackground(new java.awt.Color(255, 255, 255));
        sidePickUp.setRoundBottomLeft(10);
        sidePickUp.setRoundBottomRight(10);
        sidePickUp.setRoundTopLeft(10);
        sidePickUp.setRoundTopRight(10);
        sidePickUp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sidePickUpMouseClicked(evt);
            }
        });

        iconPickUp.setForeground(new java.awt.Color(51, 51, 51));

        labelPickUp.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelPickUp.setForeground(new java.awt.Color(51, 51, 51));
        labelPickUp.setText("Pick Up");
        labelPickUp.setPreferredSize(new java.awt.Dimension(94, 24));

        javax.swing.GroupLayout sidePickUpLayout = new javax.swing.GroupLayout(sidePickUp);
        sidePickUp.setLayout(sidePickUpLayout);
        sidePickUpLayout.setHorizontalGroup(
            sidePickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidePickUpLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconPickUp, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sidePickUpLayout.setVerticalGroup(
            sidePickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidePickUpLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sidePickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(iconPickUp, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        sideRetur.setBackground(new java.awt.Color(255, 255, 255));
        sideRetur.setRoundBottomLeft(10);
        sideRetur.setRoundBottomRight(10);
        sideRetur.setRoundTopLeft(10);
        sideRetur.setRoundTopRight(10);
        sideRetur.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sideReturMouseClicked(evt);
            }
        });

        iconRetur.setForeground(new java.awt.Color(51, 51, 51));

        labelRetur.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelRetur.setForeground(new java.awt.Color(51, 51, 51));
        labelRetur.setText("Retur");
        labelRetur.setPreferredSize(new java.awt.Dimension(94, 24));

        javax.swing.GroupLayout sideReturLayout = new javax.swing.GroupLayout(sideRetur);
        sideRetur.setLayout(sideReturLayout);
        sideReturLayout.setHorizontalGroup(
            sideReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideReturLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sideReturLayout.setVerticalGroup(
            sideReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideReturLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sideReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(iconRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        sideCancel.setBackground(new java.awt.Color(255, 255, 255));
        sideCancel.setRoundBottomLeft(10);
        sideCancel.setRoundBottomRight(10);
        sideCancel.setRoundTopLeft(10);
        sideCancel.setRoundTopRight(10);
        sideCancel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sideCancelMouseClicked(evt);
            }
        });

        iconCancel.setForeground(new java.awt.Color(51, 51, 51));

        labelCancel.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelCancel.setForeground(new java.awt.Color(51, 51, 51));
        labelCancel.setText("Cancel");
        labelCancel.setPreferredSize(new java.awt.Dimension(94, 24));

        javax.swing.GroupLayout sideCancelLayout = new javax.swing.GroupLayout(sideCancel);
        sideCancel.setLayout(sideCancelLayout);
        sideCancelLayout.setHorizontalGroup(
            sideCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideCancelLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sideCancelLayout.setVerticalGroup(
            sideCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideCancelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sideCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(iconCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        sideLaporan.setBackground(new java.awt.Color(255, 255, 255));
        sideLaporan.setRoundBottomLeft(10);
        sideLaporan.setRoundBottomRight(10);
        sideLaporan.setRoundTopLeft(10);
        sideLaporan.setRoundTopRight(10);
        sideLaporan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sideLaporanMouseClicked(evt);
            }
        });

        iconLaporan.setForeground(new java.awt.Color(51, 51, 51));

        labelLaporan.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelLaporan.setForeground(new java.awt.Color(51, 51, 51));
        labelLaporan.setText("Laporan");
        labelLaporan.setPreferredSize(new java.awt.Dimension(94, 24));

        javax.swing.GroupLayout sideLaporanLayout = new javax.swing.GroupLayout(sideLaporan);
        sideLaporan.setLayout(sideLaporanLayout);
        sideLaporanLayout.setHorizontalGroup(
            sideLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideLaporanLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sideLaporanLayout.setVerticalGroup(
            sideLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sideLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(iconLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        sideAdmin.setBackground(new java.awt.Color(255, 255, 255));
        sideAdmin.setRoundBottomLeft(10);
        sideAdmin.setRoundBottomRight(10);
        sideAdmin.setRoundTopLeft(10);
        sideAdmin.setRoundTopRight(10);
        sideAdmin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sideAdminMouseClicked(evt);
            }
        });

        iconAdmin.setForeground(new java.awt.Color(51, 51, 51));

        labelAdmin.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        labelAdmin.setForeground(new java.awt.Color(51, 51, 51));
        labelAdmin.setText("Admin");
        labelAdmin.setPreferredSize(new java.awt.Dimension(94, 24));

        javax.swing.GroupLayout sideAdminLayout = new javax.swing.GroupLayout(sideAdmin);
        sideAdmin.setLayout(sideAdminLayout);
        sideAdminLayout.setHorizontalGroup(
            sideAdminLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideAdminLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(iconAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelAdmin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        sideAdminLayout.setVerticalGroup(
            sideAdminLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideAdminLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sideAdminLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(iconAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelAdmin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        appName1.setFont(new java.awt.Font("SansSerif", 3, 24)); // NOI18N
        appName1.setForeground(new java.awt.Color(4, 156, 76));
        appName1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        appName1.setText("Resi ");

        javax.swing.GroupLayout sidePanelLayout = new javax.swing.GroupLayout(sidePanel);
        sidePanel.setLayout(sidePanelLayout);
        sidePanelLayout.setHorizontalGroup(
            sidePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidePanelLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(sidePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(logoSidePanel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sidePickUp, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sideRetur, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sideCancel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sideLaporan, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sideAdmin, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sideDashboard, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(sidePanelLayout.createSequentialGroup()
                        .addComponent(appName1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(0, 0, 0)
                        .addComponent(appName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(sidePacking, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(25, 25, 25))
        );
        sidePanelLayout.setVerticalGroup(
            sidePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidePanelLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(logoSidePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(sidePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(appName)
                    .addComponent(appName1))
                .addGap(50, 50, 50)
                .addComponent(sideDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(sidePacking, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(sidePickUp, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(sideRetur, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(sideCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(sideLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(sideAdmin, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mainPanel.setBackground(new java.awt.Color(244, 244, 244));
        mainPanel.setRoundBottomRight(10);
        mainPanel.setLayout(new java.awt.CardLayout());

        dashboardPanel.setBackground(new java.awt.Color(219, 219, 219));
        dashboardPanel.setRoundBottomRight(15);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 30)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Dashboard");

        jLabel2.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Pengiriman ke");

        jLabel17.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(51, 51, 51));
        jLabel17.setText("Tanggal");

        startDate.setBackground(new java.awt.Color(255, 255, 255, 0));
        startDate.setDateFormatString("dd MMMM yyyy");
        startDate.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        endDate.setBackground(new java.awt.Color(255, 255, 255, 0));
        endDate.setDateFormatString("dd MMMM yyyy");
        endDate.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N

        panelAllScan.setBackground(new java.awt.Color(255, 255, 255));
        panelAllScan.setPreferredSize(new java.awt.Dimension(300, 125));
        panelAllScan.setRoundBottomLeft(20);
        panelAllScan.setRoundBottomRight(20);
        panelAllScan.setRoundTopLeft(20);
        panelAllScan.setRoundTopRight(20);

        dashboardAllScan.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        dashboardAllScan.setForeground(new java.awt.Color(51, 51, 51));
        dashboardAllScan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        dashboardAllScan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/All_Scan.png"))); // NOI18N

        labelDataAllScan.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        labelDataAllScan.setForeground(new java.awt.Color(51, 51, 51));
        labelDataAllScan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelDataAllScan.setText("100");

        jLabel20.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(51, 51, 51));
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("All Scan");

        javax.swing.GroupLayout panelAllScanLayout = new javax.swing.GroupLayout(panelAllScan);
        panelAllScan.setLayout(panelAllScanLayout);
        panelAllScanLayout.setHorizontalGroup(
            panelAllScanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAllScanLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(dashboardAllScan, javax.swing.GroupLayout.DEFAULT_SIZE, 93, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelAllScanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelDataAllScan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, 121, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelAllScanLayout.setVerticalGroup(
            panelAllScanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAllScanLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelAllScanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelAllScanLayout.createSequentialGroup()
                        .addComponent(dashboardAllScan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(1, 1, 1))
                    .addGroup(panelAllScanLayout.createSequentialGroup()
                        .addComponent(labelDataAllScan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );

        panelRetur.setBackground(new java.awt.Color(255, 255, 255));
        panelRetur.setPreferredSize(new java.awt.Dimension(300, 125));
        panelRetur.setRoundBottomLeft(20);
        panelRetur.setRoundBottomRight(20);
        panelRetur.setRoundTopLeft(20);
        panelRetur.setRoundTopRight(20);

        dashboardRetur.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        dashboardRetur.setForeground(new java.awt.Color(51, 51, 51));
        dashboardRetur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        dashboardRetur.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Retur.png"))); // NOI18N

        labelDataRetur.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        labelDataRetur.setForeground(new java.awt.Color(51, 51, 51));
        labelDataRetur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelDataRetur.setText("1");

        jLabel23.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(51, 51, 51));
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Retur");

        javax.swing.GroupLayout panelReturLayout = new javax.swing.GroupLayout(panelRetur);
        panelRetur.setLayout(panelReturLayout);
        panelReturLayout.setHorizontalGroup(
            panelReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelReturLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(dashboardRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelDataRetur, javax.swing.GroupLayout.DEFAULT_SIZE, 141, Short.MAX_VALUE)
                    .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, 141, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelReturLayout.setVerticalGroup(
            panelReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelReturLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelReturLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelReturLayout.createSequentialGroup()
                        .addComponent(dashboardRetur, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE)
                        .addGap(1, 1, 1))
                    .addGroup(panelReturLayout.createSequentialGroup()
                        .addComponent(labelDataRetur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );

        panelPacking.setBackground(new java.awt.Color(255, 255, 255));
        panelPacking.setPreferredSize(new java.awt.Dimension(300, 125));
        panelPacking.setRoundBottomLeft(20);
        panelPacking.setRoundBottomRight(20);
        panelPacking.setRoundTopLeft(20);
        panelPacking.setRoundTopRight(20);

        dashboardPacking.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        dashboardPacking.setForeground(new java.awt.Color(51, 51, 51));
        dashboardPacking.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        dashboardPacking.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Packing.png"))); // NOI18N

        labelDataPacking.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        labelDataPacking.setForeground(new java.awt.Color(51, 51, 51));
        labelDataPacking.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelDataPacking.setText("0");

        jLabel26.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(51, 51, 51));
        jLabel26.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel26.setText("Packing");

        javax.swing.GroupLayout panelPackingLayout = new javax.swing.GroupLayout(panelPacking);
        panelPacking.setLayout(panelPackingLayout);
        panelPackingLayout.setHorizontalGroup(
            panelPackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPackingLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(dashboardPacking, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelPackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelDataPacking, javax.swing.GroupLayout.DEFAULT_SIZE, 133, Short.MAX_VALUE)
                    .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, 133, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelPackingLayout.setVerticalGroup(
            panelPackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPackingLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelPackingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPackingLayout.createSequentialGroup()
                        .addComponent(dashboardPacking, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(1, 1, 1))
                    .addGroup(panelPackingLayout.createSequentialGroup()
                        .addComponent(labelDataPacking, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );

        panelCancel.setBackground(new java.awt.Color(255, 255, 255));
        panelCancel.setPreferredSize(new java.awt.Dimension(300, 125));
        panelCancel.setRoundBottomLeft(20);
        panelCancel.setRoundBottomRight(20);
        panelCancel.setRoundTopLeft(20);
        panelCancel.setRoundTopRight(20);

        dashboardCancel.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        dashboardCancel.setForeground(new java.awt.Color(51, 51, 51));
        dashboardCancel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        dashboardCancel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Cancel.png"))); // NOI18N

        labelDataCancel.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        labelDataCancel.setForeground(new java.awt.Color(51, 51, 51));
        labelDataCancel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelDataCancel.setText("1");

        jLabel29.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(51, 51, 51));
        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel29.setText("Cancel");

        javax.swing.GroupLayout panelCancelLayout = new javax.swing.GroupLayout(panelCancel);
        panelCancel.setLayout(panelCancelLayout);
        panelCancelLayout.setHorizontalGroup(
            panelCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCancelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(dashboardCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelDataCancel, javax.swing.GroupLayout.DEFAULT_SIZE, 141, Short.MAX_VALUE)
                    .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, 141, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelCancelLayout.setVerticalGroup(
            panelCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCancelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelCancelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCancelLayout.createSequentialGroup()
                        .addComponent(dashboardCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(1, 1, 1))
                    .addGroup(panelCancelLayout.createSequentialGroup()
                        .addComponent(labelDataCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );

        panelPickUp.setBackground(new java.awt.Color(255, 255, 255));
        panelPickUp.setPreferredSize(new java.awt.Dimension(300, 125));
        panelPickUp.setRoundBottomLeft(20);
        panelPickUp.setRoundBottomRight(20);
        panelPickUp.setRoundTopLeft(20);
        panelPickUp.setRoundTopRight(20);

        dashboardPickUp.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        dashboardPickUp.setForeground(new java.awt.Color(51, 51, 51));
        dashboardPickUp.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        dashboardPickUp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Pick_Up.png"))); // NOI18N

        labelDataPickUp.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        labelDataPickUp.setForeground(new java.awt.Color(51, 51, 51));
        labelDataPickUp.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelDataPickUp.setText("98");

        jLabel32.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(51, 51, 51));
        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel32.setText("Pick Up");

        javax.swing.GroupLayout panelPickUpLayout = new javax.swing.GroupLayout(panelPickUp);
        panelPickUp.setLayout(panelPickUpLayout);
        panelPickUpLayout.setHorizontalGroup(
            panelPickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPickUpLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(dashboardPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelPickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(labelDataPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, 131, Short.MAX_VALUE)
                    .addComponent(jLabel32, javax.swing.GroupLayout.DEFAULT_SIZE, 131, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelPickUpLayout.setVerticalGroup(
            panelPickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPickUpLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelPickUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelPickUpLayout.createSequentialGroup()
                        .addComponent(dashboardPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(1, 1, 1))
                    .addGroup(panelPickUpLayout.createSequentialGroup()
                        .addComponent(labelDataPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel32, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );

        cbbPengiriman.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Satu", "Dua", "Tiga", "Empat" }));

        javax.swing.GroupLayout dashboardPanelLayout = new javax.swing.GroupLayout(dashboardPanel);
        dashboardPanel.setLayout(dashboardPanelLayout);
        dashboardPanelLayout.setHorizontalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addGap(150, 150, 150)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(cbbPengiriman, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 98, Short.MAX_VALUE)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addComponent(startDate, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                        .addGap(0, 0, 0)
                        .addComponent(endDate, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE))
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(150, 150, 150))
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addContainerGap(61, Short.MAX_VALUE)
                .addComponent(panelAllScan, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(60, 60, 60)
                .addComponent(panelPacking, javax.swing.GroupLayout.DEFAULT_SIZE, 259, Short.MAX_VALUE)
                .addGap(60, 60, 60)
                .addComponent(panelPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, 257, Short.MAX_VALUE)
                .addContainerGap(61, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dashboardPanelLayout.createSequentialGroup()
                .addContainerGap(212, Short.MAX_VALUE)
                .addComponent(panelRetur, javax.swing.GroupLayout.DEFAULT_SIZE, 267, Short.MAX_VALUE)
                .addGap(60, 60, 60)
                .addComponent(panelCancel, javax.swing.GroupLayout.DEFAULT_SIZE, 267, Short.MAX_VALUE)
                .addContainerGap(212, Short.MAX_VALUE))
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboardPanelLayout.setVerticalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addGap(48, 48, 48)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel17))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(cbbPengiriman, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(endDate, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                        .addComponent(startDate, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(65, 65, 65)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelPickUp, javax.swing.GroupLayout.DEFAULT_SIZE, 121, Short.MAX_VALUE)
                    .addComponent(panelAllScan, javax.swing.GroupLayout.DEFAULT_SIZE, 121, Short.MAX_VALUE)
                    .addComponent(panelPacking, javax.swing.GroupLayout.DEFAULT_SIZE, 121, Short.MAX_VALUE))
                .addGap(60, 60, 60)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelRetur, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE)
                    .addComponent(panelCancel, javax.swing.GroupLayout.DEFAULT_SIZE, 123, Short.MAX_VALUE))
                .addContainerGap(152, Short.MAX_VALUE))
        );

        mainPanel.add(dashboardPanel, "card2");

        panelHeader.setBackground(new java.awt.Color(219, 219, 219));
        panelHeader.setRoundTopRight(10);
        panelHeader.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                panelHeaderMouseDragged(evt);
            }
        });
        panelHeader.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelHeaderMouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                panelHeaderMousePressed(evt);
            }
        });

        cmdClose.setForeground(new java.awt.Color(51, 51, 51));
        cmdClose.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Close.png"))); // NOI18N
        cmdClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cmdCloseMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cmdCloseMouseEntered(evt);
            }
        });

        cmdMaximize.setForeground(new java.awt.Color(51, 51, 51));
        cmdMaximize.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Maximize.png"))); // NOI18N
        cmdMaximize.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cmdMaximizeMouseClicked(evt);
            }
        });

        cmdMinimize.setForeground(new java.awt.Color(51, 51, 51));
        cmdMinimize.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/resi_tracker/image/Minimize.png"))); // NOI18N
        cmdMinimize.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cmdMinimizeMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(cmdMinimize, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(cmdMaximize, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(cmdClose, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmdMinimize, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmdMaximize, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmdClose, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(sidePanel, javax.swing.GroupLayout.DEFAULT_SIZE, 722, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(0, 0, 0))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void sidePackingMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sidePackingMouseClicked
        updatePanelBackground(sidePacking);
        packingPanel.updateTableData();
        packingPanel.clear();
        packingPanel.setPreferredSize(new Dimension(mainPanel.getWidth(), packingPanel.getPreferredSize().height));
        clearDateChooserTooltips();
        mainPanel.removeAll();
        mainPanel.add(packingPanel);
        mainPanel.revalidate();
        mainPanel.repaint();

    }//GEN-LAST:event_sidePackingMouseClicked

    private void sidePickUpMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sidePickUpMouseClicked
        updatePanelBackground(sidePickUp);
        pickUpPanel.setPengirimanTerakhir(pickUpPanel.getPengirimanKeTerakhirDariPacking());
        pickUpPanel.updateTableData();
        pickUpPanel.setScannedBy();
        pickUpPanel.setPreferredSize(new Dimension(mainPanel.getWidth(), pickUpPanel.getPreferredSize().height));
        clearDateChooserTooltips();
        mainPanel.removeAll();
        mainPanel.add(pickUpPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }//GEN-LAST:event_sidePickUpMouseClicked

    private void sideReturMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sideReturMouseClicked
        updatePanelBackground(sideRetur);
        Retur returPanel = new Retur();
        returPanel.setPreferredSize(new Dimension(mainPanel.getWidth(), returPanel.getPreferredSize().height));
        clearDateChooserTooltips();
        mainPanel.removeAll();
        mainPanel.add(returPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }//GEN-LAST:event_sideReturMouseClicked

    private void sideCancelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sideCancelMouseClicked
        updatePanelBackground(sideCancel);
        Cancel cancelPanel = new Cancel();
        cancelPanel.setPreferredSize(new Dimension(mainPanel.getWidth(), cancelPanel.getPreferredSize().height));
        clearDateChooserTooltips();
        mainPanel.removeAll();
        mainPanel.add(cancelPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }//GEN-LAST:event_sideCancelMouseClicked

    private void sideLaporanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sideLaporanMouseClicked
        updatePanelBackground(sideLaporan);
        Laporan laporanPanel = new Laporan();
        laporanPanel.setPreferredSize(new Dimension(mainPanel.getWidth(), laporanPanel.getPreferredSize().height));
        clearDateChooserTooltips();
        mainPanel.removeAll();
        mainPanel.add(laporanPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }//GEN-LAST:event_sideLaporanMouseClicked

    private void sideAdminMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sideAdminMouseClicked
        updatePanelBackground(sideAdmin);
        Admin adminPanel = new Admin();
        adminPanel.setPreferredSize(new Dimension(mainPanel.getWidth(), adminPanel.getPreferredSize().height));
        mainPanel.removeAll();
        mainPanel.add(adminPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }//GEN-LAST:event_sideAdminMouseClicked

    private void sideDashboardMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sideDashboardMouseClicked
        cbbPengiriman.addActionListener(e -> loadDashboardStats());
        loadDashboardStats();
        updatePanelBackground(sideDashboard);
        dashboardPanel.revalidate();
        dashboardPanel.repaint();
        clearDateChooserTooltips();
        mainPanel.removeAll();
        mainPanel.add(dashboardPanel);
        mainPanel.revalidate();
        mainPanel.repaint();
    }//GEN-LAST:event_sideDashboardMouseClicked

    private void panelHeaderMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHeaderMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_panelHeaderMouseClicked

    private void cmdCloseMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cmdCloseMouseClicked
        System.exit(0);
    }//GEN-LAST:event_cmdCloseMouseClicked

    private void cmdMinimizeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cmdMinimizeMouseClicked
        setExtendedState(JFrame.ICONIFIED);
    }//GEN-LAST:event_cmdMinimizeMouseClicked

    private void cmdMaximizeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cmdMaximizeMouseClicked
        if (isMaximized) {
            setSize(defaultSize);
            setLocationRelativeTo(null);
            isMaximized = false;
        } else {
            maximizeWindow();
            isMaximized = true;
        }
    }//GEN-LAST:event_cmdMaximizeMouseClicked

    private void panelHeaderMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHeaderMousePressed
        Point loc = this.getLocation();
        X = evt.getXOnScreen() - loc.x;
        Y = evt.getYOnScreen() - loc.y;
    }//GEN-LAST:event_panelHeaderMousePressed

    private void panelHeaderMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHeaderMouseDragged
        this.setLocation(evt.getXOnScreen() - X, evt.getYOnScreen() - Y);
    }//GEN-LAST:event_panelHeaderMouseDragged

    private void sidePanelMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sidePanelMousePressed
        X = evt.getX();
        Y = evt.getY();
    }//GEN-LAST:event_sidePanelMousePressed

    private void sidePanelMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sidePanelMouseDragged
        int XX = evt.getXOnScreen();
        int YY = evt.getYOnScreen();
        this.setLocation(XX - X, YY - Y);
    }//GEN-LAST:event_sidePanelMouseDragged

    private void formMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMousePressed

    }//GEN-LAST:event_formMousePressed

    private void formMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseDragged

    }//GEN-LAST:event_formMouseDragged

    private void cmdCloseMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cmdCloseMouseEntered

    }//GEN-LAST:event_cmdCloseMouseEntered

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new Dashboard().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel appName;
    private javax.swing.JLabel appName1;
    private com.resi_tracker.component.ComboBoxCustom cbbPengiriman;
    private javax.swing.JLabel cmdClose;
    private javax.swing.JLabel cmdMaximize;
    private javax.swing.JLabel cmdMinimize;
    private javax.swing.JLabel dashboardAllScan;
    private javax.swing.JLabel dashboardCancel;
    private javax.swing.JLabel dashboardPacking;
    private com.resi_tracker.component.Panel dashboardPanel;
    private javax.swing.JLabel dashboardPickUp;
    private javax.swing.JLabel dashboardRetur;
    private com.toedter.calendar.JDateChooser endDate;
    private javax.swing.JLabel iconAdmin;
    private javax.swing.JLabel iconCancel;
    private javax.swing.JLabel iconDashboard;
    private javax.swing.JLabel iconLaporan;
    private javax.swing.JLabel iconPacking;
    private javax.swing.JLabel iconPickUp;
    private javax.swing.JLabel iconRetur;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel labelAdmin;
    private javax.swing.JLabel labelCancel;
    private javax.swing.JLabel labelDashboard;
    private javax.swing.JLabel labelDataAllScan;
    private javax.swing.JLabel labelDataCancel;
    private javax.swing.JLabel labelDataPacking;
    private javax.swing.JLabel labelDataPickUp;
    private javax.swing.JLabel labelDataRetur;
    private javax.swing.JLabel labelLaporan;
    private javax.swing.JLabel labelPacking;
    private javax.swing.JLabel labelPickUp;
    private javax.swing.JLabel labelRetur;
    private javax.swing.JLabel logoSidePanel;
    private com.resi_tracker.component.Panel mainPanel;
    private com.resi_tracker.component.Panel panelAllScan;
    private com.resi_tracker.component.Panel panelCancel;
    private com.resi_tracker.component.Panel panelHeader;
    private com.resi_tracker.component.Panel panelPacking;
    private com.resi_tracker.component.Panel panelPickUp;
    private com.resi_tracker.component.Panel panelRetur;
    private com.resi_tracker.component.Panel sideAdmin;
    private com.resi_tracker.component.Panel sideCancel;
    private com.resi_tracker.component.Panel sideDashboard;
    private com.resi_tracker.component.Panel sideLaporan;
    private com.resi_tracker.component.Panel sidePacking;
    private com.resi_tracker.component.Panel sidePanel;
    private com.resi_tracker.component.Panel sidePickUp;
    private com.resi_tracker.component.Panel sideRetur;
    private com.toedter.calendar.JDateChooser startDate;
    // End of variables declaration//GEN-END:variables
}
