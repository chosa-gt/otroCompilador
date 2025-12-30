package backend;

import java.util.ArrayList;
import java.util.List;

public class GeneradorCodigo {
    public static List<Cuadruplo> cuadruplos = new ArrayList<>();
    private static int contadorTemporales = 0;
    private static int contadorEtiquetas = 0;

    public static void generar(String op, String arg1, String arg2, String res) {
        cuadruplos.add(new Cuadruplo(op, arg1, arg2, res));
        System.out.println("GEN: " + op + ", " + arg1 + ", " + arg2 + ", " + res);
    }

    public static String nuevoTemporal() {
        return "_t" + (++contadorTemporales);
    }

    public static String nuevaEtiqueta() {
        return "L" + (++contadorEtiquetas);
    }

    public static void limpiar() {
        cuadruplos.clear();
        contadorTemporales = 0;
        contadorEtiquetas = 0;
    }

    public static List<Cuadruplo> obtenerTodos() {
        return cuadruplos;
    }
}
