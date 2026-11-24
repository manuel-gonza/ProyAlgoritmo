package triaje;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import triaje.vista.VentanaTriaje;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
                Logger.getLogger(Main.class.getName()).log(Level.FINE, "Se usa el estilo Swing disponible.", ex);
            }
            new VentanaTriaje().setVisible(true);
        });
    }
}
