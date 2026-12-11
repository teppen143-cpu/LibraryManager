package com.library;

import com.library.ui.KestrelFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KestrelFrame().setVisible(true));
    }
}
