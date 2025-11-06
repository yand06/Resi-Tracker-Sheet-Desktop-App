package com.resi_tracker.component;

import com.resi_tracker.component.Panel;
import java.awt.Cursor;

public class viewController {

    public void setCursorPanel(com.resi_tracker.component.Panel[] panels) {
        for (Panel panel : panels) {
            panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }
}
