package util;

import java.util.ArrayList;
import java.util.List;

public class ManejadorErrores {
    public static List<ErrorCompilador> errores = new ArrayList<>();

    public static void agregar(String tipo, String mensaje, int linea, int columna) {
        errores.add(new ErrorCompilador(tipo, mensaje, linea, columna));
    }

    public static void limpiar() {
        errores.clear();
    }
}
