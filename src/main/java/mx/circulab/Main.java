package mx.circulab;

import java.util.Locale;
import javax.swing.SwingUtilities;
import mx.circulab.vista.Estilo;
import mx.circulab.vista.MainFrame;

public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("es-MX"));
        SwingUtilities.invokeLater(() -> {
            Estilo.aplicarGlobal();
            new MainFrame().setVisible(true);
        });
    }
}
