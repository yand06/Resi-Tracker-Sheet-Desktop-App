package com.resi_tracker.component;

import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.*;
import java.awt.*;

public class ModernScrollBarUI extends BasicScrollBarUI {

    private static final int SCROLLBAR_SIZE = 10;
    private static final int ARC = 10;

    // ✨ Abu-abu sedang, tidak terlalu gelap/terang
    private static final Color THUMB_COLOR = new Color(145, 145, 145, 160);
    private static final Color THUMB_HOVER_COLOR = new Color(120, 120, 120, 200);

    private boolean isThumbHovered = false;

    public ModernScrollBarUI() {
        thumbListener = new javax.swing.event.MouseInputAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                if (getThumbBounds().contains(e.getPoint())) {
                    if (!isThumbHovered) {
                        isThumbHovered = true;
                        scrollbar.repaint();
                    }
                } else {
                    if (isThumbHovered) {
                        isThumbHovered = false;
                        scrollbar.repaint();
                    }
                }
            }
        };
    }

    @Override
    protected void installListeners() {
        super.installListeners();
        scrollbar.addMouseMotionListener(thumbListener);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (!scrollbar.isEnabled() || thumbBounds.width > thumbBounds.height && thumbBounds.height < 2) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setPaint(isThumbHovered ? THUMB_HOVER_COLOR : THUMB_COLOR);
        g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, ARC, ARC);
        g2.dispose();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // Kosongkan track (transparan)
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createZeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createZeroButton();
    }

    private JButton createZeroButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        return button;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            return new Dimension(SCROLLBAR_SIZE, 0);
        } else {
            return new Dimension(0, SCROLLBAR_SIZE);
        }
    }

    private javax.swing.event.MouseInputAdapter thumbListener;
}
