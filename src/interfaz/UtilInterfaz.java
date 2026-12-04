package interfaz;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.DefaultListModel;
import javax.swing.JList;

/**
 * Métodos pequeños que usan varios paneles.
 */
public class UtilInterfaz {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Las listas de la fachada vienen como "id | nombre | ...".
     * @return el id, o null si la línea es null.
     */
    public static String darId(String linea) {
        if (linea == null) {
            return null;
        }
        int separador = linea.indexOf(" | ");
        if (separador < 0) {
            return linea.trim();
        }
        return linea.substring(0, separador).trim();
    }

    /** @return la fecha, o null si el texto no tiene el formato DD/MM/AAAA. */
    public static LocalDate leerFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Reemplaza el contenido de una lista de Swing con las líneas dadas. */
    public static void llenarLista(JList<String> lista, java.util.List<String> lineas) {
        DefaultListModel<String> modelo = new DefaultListModel<String>();
        for (int i = 0; i < lineas.size(); i++) {
            modelo.addElement(lineas.get(i));
        }
        lista.setModel(modelo);
    }

    /** "Tienda Norte (5 productos)" -> "Tienda Norte". */
    public static String nombreTienda(String linea) {
        int parentesis = linea.indexOf(" (");
        if (parentesis < 0) {
            return linea.trim();
        }
        return linea.substring(0, parentesis).trim();
    }
}
