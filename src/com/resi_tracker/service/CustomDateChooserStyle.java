package com.resi_tracker.service;

import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CustomDateChooserStyle {

    private static JDialog currentPopup = null;
    private static boolean popupJustClosed = false;

    private static Calendar currentCalendar = Calendar.getInstance();

    // === Rounded Border ===
    static class RoundedBorder extends AbstractBorder {

        private final int radius;
        private final Color borderColor;

        public RoundedBorder(int radius, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    // === Rounded Panel ===
    static class RoundedPanel extends JPanel {

        private final int radius;

        public RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    // === Rounded Button ===
    static class RoundedButtonUI extends BasicButtonUI {

        private final int radius;
        private final Color backgroundColor;
        private final Color textColor;

        public RoundedButtonUI(int radius, Color backgroundColor, Color textColor) {
            this.radius = radius;
            this.backgroundColor = backgroundColor;
            this.textColor = textColor;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton button = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int diameter = Math.min(c.getWidth(), c.getHeight());
            int x = (c.getWidth() - diameter) / 2;
            int y = (c.getHeight() - diameter) / 2;

            g2.setColor(backgroundColor);
            g2.fillOval(x, y, diameter, diameter);

            g2.setColor(textColor);
            g2.setFont(c.getFont());
            FontMetrics fm = g2.getFontMetrics();
            String text = button.getText();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getAscent();

            int textX = (c.getWidth() - textWidth) / 2;
            int textY = (c.getHeight() + textHeight) / 2 - 2;
            g2.drawString(text, textX, textY);

            g2.dispose();
        }
    }

    // === Apply Custom Style ===
    public static void applyCustomStyle(JDateChooser dateChooser) {
        if (dateChooser.getDate() == null) {
            dateChooser.setDate(new Date());
        }
        styleInputField(dateChooser);
        overrideCalendarButton(dateChooser);
        dateChooser.setDateFormatString("dd MMMM yyyy");
        ToolTipManager.sharedInstance().unregisterComponent(dateChooser.getDateEditor().getUiComponent());
    }

    private static void styleInputField(JDateChooser dateChooser) {
        JTextField textField = (JTextField) dateChooser.getDateEditor().getUiComponent();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 11)); // 16 -> 11
        textField.setPreferredSize(new Dimension(150, 30));      // 220x45 -> 150x30
        textField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(6, 10, 6, 28)
        ));
        textField.setToolTipText(null);
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                textField.setToolTipText(null);
            }
        });

    }

    private static void overrideCalendarButton(JDateChooser dateChooser) {
        JButton calendarButton = dateChooser.getCalendarButton();

        for (ActionListener listener : calendarButton.getActionListeners()) {
            calendarButton.removeActionListener(listener);
        }

        calendarButton.setBorder(BorderFactory.createEmptyBorder());
        calendarButton.setContentAreaFilled(false);
        calendarButton.setFocusPainted(false);
        calendarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calendarButton.setIcon(UIManager.getIcon("FileView.directoryIcon"));
        calendarButton.setPreferredSize(new Dimension(30, 30));

        calendarButton.addActionListener(e -> showCustomCalendar(dateChooser));
    }

    private static void showCustomCalendar(JDateChooser dateChooser) {
        if (popupJustClosed) {
            popupJustClosed = false;
            return;
        }

        if (currentPopup != null) {
            if (currentPopup.isShowing()) {
                currentPopup.dispose();
            }
            currentPopup = null;
            popupJustClosed = true;
            return;
        }

        Date selectedDate = dateChooser.getDate();
        currentCalendar.setTime(selectedDate != null ? selectedDate : new Date());

        currentPopup = new JDialog((Frame) SwingUtilities.getWindowAncestor(dateChooser), false);
        currentPopup.setUndecorated(true);
        currentPopup.setFocusableWindowState(true);
        currentPopup.getRootPane().setBorder(BorderFactory.createEmptyBorder());

        JPanel panel = createCalendarPanel(dateChooser, currentPopup);
        currentPopup.add(panel);
        currentPopup.pack();

        Point location = dateChooser.getLocationOnScreen();
        currentPopup.setLocation(location.x, location.y + dateChooser.getHeight() + 4);

        // Tutup otomatis jika kehilangan fokus
        currentPopup.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                if (currentPopup != null && currentPopup.isVisible()) {
                    currentPopup.dispose();
                    currentPopup = null;
                    popupJustClosed = true;
                }
            }

            @Override
            public void windowClosed(WindowEvent e) {
                currentPopup = null;
                popupJustClosed = true;
            }
        });

        currentPopup.setVisible(true);
        currentPopup.requestFocus();
    }

    private static JPanel createCalendarPanel(JDateChooser dateChooser, JDialog popup) {
        RoundedPanel mainPanel = new RoundedPanel(10);
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setPreferredSize(new Dimension(230, 260)); // sekitar 70% dari sebelumnya
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        mainPanel.add(createNavigationPanel(dateChooser, popup), BorderLayout.NORTH);
        mainPanel.add(createCalendarGrid(dateChooser, popup), BorderLayout.CENTER);
        return mainPanel;
    }

    private static JPanel createNavigationPanel(JDateChooser dateChooser, JDialog popup) {
        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setBackground(Color.WHITE);
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton prevButton = createNavButton("❮");
        JButton nextButton = createNavButton("❯");

        prevButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                prevButton.setForeground(new Color(100, 100, 100));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                prevButton.setForeground(Color.BLACK);
            }
        });

        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy");
        JLabel monthLabel = new JLabel(monthFormat.format(currentCalendar.getTime()), SwingConstants.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        monthLabel.setForeground(Color.BLACK);

        prevButton.addActionListener(e -> {
            currentCalendar.add(Calendar.MONTH, -1);
            refreshCalendarPanel(dateChooser, popup);
        });

        nextButton.addActionListener(e -> {
            currentCalendar.add(Calendar.MONTH, 1);
            refreshCalendarPanel(dateChooser, popup);
        });

        navPanel.add(prevButton, BorderLayout.WEST);
        navPanel.add(monthLabel, BorderLayout.CENTER);
        navPanel.add(nextButton, BorderLayout.EAST);

        return navPanel;
    }

    private static void refreshCalendarPanel(JDateChooser dateChooser, JDialog popup) {
        popup.getContentPane().removeAll();
        popup.getContentPane().add(createCalendarPanel(dateChooser, popup));
        popup.revalidate();
        popup.repaint();
    }

    private static JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JPanel createCalendarGrid(JDateChooser dateChooser, JDialog popup) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);

        JPanel header = new JPanel(new GridLayout(1, 7));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        String[] days = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        for (String d : days) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setForeground(new Color(160, 160, 160));
            header.add(lbl);
        }

        JPanel grid = new JPanel(new GridLayout(6, 7, 8, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        grid.setLayout(new GridLayout(6, 7, 4, 4));
        grid.setBackground(Color.WHITE);

        Calendar cal = (Calendar) currentCalendar.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);

        int startDay = cal.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar prev = (Calendar) cal.clone();
        prev.add(Calendar.MONTH, -1);
        int daysInPrevMonth = prev.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = startDay - 1; i >= 0; i--) {
            grid.add(createDayButton(String.valueOf(daysInPrevMonth - i), false, false));
        }

        Date today = new Date();
        Calendar todayCal = Calendar.getInstance();
        todayCal.setTime(today);

        Calendar selectedCal = Calendar.getInstance();
        if (dateChooser.getDate() != null) {
            selectedCal.setTime(dateChooser.getDate());
        }

        for (int day = 1; day <= daysInMonth; day++) {
            cal.set(Calendar.DAY_OF_MONTH, day);
            boolean isToday = isSameDay(todayCal, cal);
            boolean isSelected = isSameDay(selectedCal, cal);

            JButton btn = createDayButton(String.valueOf(day), true, false);

            if (isSelected) {
                btn.setUI(new RoundedButtonUI(100, new Color(4, 156, 76), Color.WHITE));
            } else if (isToday) {
                btn.setForeground(Color.RED);
            }

            int finalDay = day;
            btn.addActionListener(e -> {
                Calendar newDate = (Calendar) currentCalendar.clone();
                newDate.set(Calendar.DAY_OF_MONTH, finalDay);
                dateChooser.setDate(newDate.getTime());
                popup.dispose();
                currentPopup = null;
            });

            // Tambahkan efek hover hanya jika bukan selected atau today
            if (!isSelected && !isToday) {
                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        btn.setUI(new RoundedButtonUI(100, new Color(230, 240, 255), Color.BLACK));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        btn.setUI(new BasicButtonUI());
                    }
                });
            }

            grid.add(btn);
        }

        int totalCells = 42; // 6 minggu * 7 hari
        int filledCells = startDay + daysInMonth;
        int remaining = totalCells - filledCells;

        for (int i = 1; i <= remaining; i++) {
            grid.add(createDayButton(String.valueOf(i), false, false));
        }

        container.add(header, BorderLayout.NORTH);
        container.add(grid, BorderLayout.CENTER);
        return container;
    }

    private static JButton createDayButton(String text, boolean active, boolean enableHover) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(26, 26));

        if (!active) {
            button.setForeground(new Color(200, 200, 200));
        } else {
            button.setForeground(Color.BLACK);
        }

        // Tambahkan efek hover hanya kalau memang diizinkan
        if (enableHover) {
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setUI(new RoundedButtonUI(100, new Color(230, 240, 255), Color.BLACK));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setUI(new BasicButtonUI());
                }
            });
        }

        return button;
    }

    private static boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
                && cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    public static JDateChooser createStyledDateChooser() {
        JDateChooser chooser = new JDateChooser();
        chooser.setDate(new Date());
        applyCustomStyle(chooser);
        return chooser;
    }

    /*
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Custom DateChooser - Final Version");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 50));
            frame.getContentPane().setBackground(new Color(245, 245, 245));

            JDateChooser dateChooser = createStyledDateChooser();
            frame.add(dateChooser);

            frame.setSize(450, 200);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
     */
}
