package com.resi_tracker.service;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class ResizableFrameHelper {

    private static final int RESIZE_MARGIN = 8;
    private boolean isResizing = false;
    private int cursorType = Cursor.DEFAULT_CURSOR;
    private Point dragStart = null;

    private final JFrame frame;

    public ResizableFrameHelper(JFrame frame) {
        this.frame = frame;
        initResizeListener();
    }

    private void initResizeListener() {
        frame.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragStart = e.getPoint();
                detectResize(dragStart);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isResizing = false;
                frame.setCursor(Cursor.getDefaultCursor());
            }
        });

        frame.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateCursor(e.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                performResize(e);
            }
        });
    }

    private void updateCursor(Point p) {
        int w = frame.getWidth();
        int h = frame.getHeight();

        if (p.x >= w - RESIZE_MARGIN && p.y >= h - RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
            cursorType = Cursor.SE_RESIZE_CURSOR;
        } else if (p.x <= RESIZE_MARGIN && p.y >= h - RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.SW_RESIZE_CURSOR));
            cursorType = Cursor.SW_RESIZE_CURSOR;
        } else if (p.x >= w - RESIZE_MARGIN && p.y <= RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.NE_RESIZE_CURSOR));
            cursorType = Cursor.NE_RESIZE_CURSOR;
        } else if (p.x <= RESIZE_MARGIN && p.y <= RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.NW_RESIZE_CURSOR));
            cursorType = Cursor.NW_RESIZE_CURSOR;
        } else if (p.x >= w - RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
            cursorType = Cursor.E_RESIZE_CURSOR;
        } else if (p.x <= RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR));
            cursorType = Cursor.W_RESIZE_CURSOR;
        } else if (p.y >= h - RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR));
            cursorType = Cursor.S_RESIZE_CURSOR;
        } else if (p.y <= RESIZE_MARGIN) {
            frame.setCursor(Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR));
            cursorType = Cursor.N_RESIZE_CURSOR;
        } else {
            frame.setCursor(Cursor.getDefaultCursor());
            cursorType = Cursor.DEFAULT_CURSOR;
        }
    }

    private void detectResize(Point p) {
        int w = frame.getWidth();
        int h = frame.getHeight();
        isResizing = (p.x >= w - RESIZE_MARGIN
                || p.x <= RESIZE_MARGIN
                || p.y >= h - RESIZE_MARGIN
                || p.y <= RESIZE_MARGIN);
    }

    private void performResize(MouseEvent evt) {
        if (!isResizing) {
            return;
        }

        Rectangle bounds = frame.getBounds();
        Point screenPoint = evt.getLocationOnScreen();

        // Mengubah ukuran jendela sesuai dengan arah resize
        switch (cursorType) {
            case Cursor.E_RESIZE_CURSOR:
                bounds.width = screenPoint.x - bounds.x;
                break;
            case Cursor.S_RESIZE_CURSOR:
                bounds.height = screenPoint.y - bounds.y;
                break;
            case Cursor.SE_RESIZE_CURSOR:
                bounds.width = screenPoint.x - bounds.x;
                bounds.height = screenPoint.y - bounds.y;
                break;
            case Cursor.W_RESIZE_CURSOR:
                int dx = bounds.x - screenPoint.x;
                bounds.x = screenPoint.x;
                bounds.width += dx;
                break;
            case Cursor.N_RESIZE_CURSOR:
                int dy = bounds.y - screenPoint.y;
                bounds.y = screenPoint.y;
                bounds.height += dy;
                break;
            case Cursor.SW_RESIZE_CURSOR:
                int dxSW = bounds.x - screenPoint.x;
                int dySW = screenPoint.y - bounds.y;
                bounds.x = screenPoint.x;
                bounds.width += dxSW;
                bounds.height = dySW;
                break;
            case Cursor.NW_RESIZE_CURSOR:
                int dxNW = bounds.x - screenPoint.x;
                int dyNW = bounds.y - screenPoint.y;
                bounds.x = screenPoint.x;
                bounds.y = screenPoint.y;
                bounds.width += dxNW;
                bounds.height += dyNW;
                break;
            case Cursor.NE_RESIZE_CURSOR:
                int dyNE = bounds.y - screenPoint.y;
                bounds.y = screenPoint.y;
                bounds.height += dyNE;
                bounds.width = screenPoint.x - bounds.x;
                break;
        }

        // Pastikan ukuran minimal jendela
        if (bounds.width < 800) {
            bounds.width = 800;
        }
        if (bounds.height < 600) {
            bounds.height = 600;
        }

        // Terapkan ukuran baru dan set shape agar tetap rounded
        frame.setBounds(bounds);
        frame.setShape(new RoundRectangle2D.Double(0, 0, bounds.width, bounds.height, 20, 20));
    }

}
