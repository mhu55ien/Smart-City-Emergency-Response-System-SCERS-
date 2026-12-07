package scers;

import scers.gui.SmartRescueFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartRescueFrame frame = new SmartRescueFrame();
            frame.setVisible(true);
        });
    }
}
