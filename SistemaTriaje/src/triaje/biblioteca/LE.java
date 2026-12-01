package triaje.biblioteca;

import java.util.concurrent.CancellationException;
import javax.swing.JOptionPane;

/**
 * Librería de lectura/escritura basada en LE.doc proporcionado (autor original: DJL).
 * Se conservan sus métodos públicos en el paquete triaje.biblioteca. Adaptaciones: cancelar devuelve
 * null en leerString; las lecturas primitivas lanzan CancellationException;
 * validación iterativa para evitar recursión ilimitada y acceso a cadenas vacías.
 */
public final class LE {
    private LE() { }

    public static String leerString(String mensaje) {
        return JOptionPane.showInputDialog(null, mensaje, "Ingreso de datos",
                JOptionPane.QUESTION_MESSAGE);
    }

    private static String leerObligatorio(String mensaje) {
        String entrada = leerString(mensaje);
        if (entrada == null) { throw new CancellationException("Entrada cancelada."); }
        return entrada.trim();
    }

    public static char leerChar(String mensaje) {
        while (true) {
            String entrada = leerObligatorio(mensaje);
            if (entrada.length() == 1) { return entrada.charAt(0); }
            mostrarError("Debe ingresar exactamente un carácter.");
        }
    }

    public static int leerInt(String mensaje) {
        while (true) {
            try { return Integer.parseInt(leerObligatorio(mensaje)); }
            catch (NumberFormatException ex) { mostrarError("Ingrese un entero válido."); }
        }
    }

    public static long leerLong(String mensaje) {
        while (true) {
            try { return Long.parseLong(leerObligatorio(mensaje)); }
            catch (NumberFormatException ex) { mostrarError("Ingrese un entero válido."); }
        }
    }

    public static double leerDouble(String mensaje) {
        while (true) {
            try {
                double valor = Double.parseDouble(leerObligatorio(mensaje));
                if (Double.isFinite(valor)) { return valor; }
            } catch (NumberFormatException ex) { /* Se informa debajo y se reintenta. */ }
            mostrarError("Ingrese un número real finito; use punto decimal.");
        }
    }

    public static float leerFloat(String mensaje) {
        while (true) {
            try {
                float valor = Float.parseFloat(leerObligatorio(mensaje));
                if (Float.isFinite(valor)) { return valor; }
            } catch (NumberFormatException ex) { /* Se informa debajo y se reintenta. */ }
            mostrarError("Ingrese un número real finito; use punto decimal.");
        }
    }

    public static void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
    public static void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
    public static void mostrarInformacion(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
    public static void mostrarPregunta(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Pregunta", JOptionPane.QUESTION_MESSAGE);
    }
    public static int mostrarPreguntaOpcion2(String mensaje) {
        return JOptionPane.showConfirmDialog(null, mensaje, "Confirmación",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    }
    public static int mostrarPreguntaOpcion3(String mensaje) {
        return JOptionPane.showConfirmDialog(null, mensaje, "Confirmación",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
    }
    public static void mostrarResultado(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Resultado", JOptionPane.PLAIN_MESSAGE);
    }
}
