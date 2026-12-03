package com.fitpulse.util;

import java.awt.Toolkit;

/**
 * AlertSound - Plays a beep for DUE SOON / EXPIRED / DENIED events.
 * Works in both the Swing GUI and the console version.
 */
public final class AlertSound {

    private AlertSound() {}

    /** Beep several times for a more noticeable alert. */
    public static void beep(int times) {
        for (int i = 0; i < times; i++) {
            try {
                Toolkit.getDefaultToolkit().beep();
            } catch (Throwable t) {
                // headless / no audio device: fall back to terminal bell
                System.out.print("\007");
                System.out.flush();
            }
            try { Thread.sleep(180); } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public static void beepForStatus(String status) {
        if ("EXPIRED".equalsIgnoreCase(status)) beep(3);
        else if ("DUE SOON".equalsIgnoreCase(status)) beep(2);
    }
}
