package util;

import java.util.ArrayList;
import java.util.List;

public class TablaSimbolos {
    // Lista estática para facilitar acceso desde CUP (actions)
    // En un compilador real más complejo, esto se pasaría como contexto.
    public static List<Simbolo> simbolos = new ArrayList<>();

    public static void agregar(String id, String tipo, String valor, int linea, int columna) {
        System.out.println("DEBUG: Agregando simbolo [" + id + ", " + tipo + ", " + valor + "]");
        // Evitar duplicados simples si es necesario, por ahora permitimos todo
        simbolos.add(new Simbolo(id, tipo, valor, linea, columna));
    }

    public static void limpiar() {
        simbolos.clear();
    }

    public static Simbolo buscar(String id) {
        for (Simbolo s : simbolos) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    public static List<Simbolo> obtenerTodos() {
        return simbolos;
    }
}
