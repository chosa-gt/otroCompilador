package backend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Optimizador {

    /**
     * Optimiza una lista de cuádruplos aplicando técnicas básicas de optimización
     */
    public static List<Cuadruplo> optimizar(List<Cuadruplo> cuadruplos) {
        List<Cuadruplo> optimizados = new ArrayList<>(cuadruplos);

        // Aplicar optimizaciones en orden
        optimizados = propagarConstantes(optimizados);
        optimizados = eliminarCodigoMuerto(optimizados);

        return optimizados;
    }

    /**
     * Propagación de constantes: reemplaza variables con valores constantes
     * conocidos
     */
    private static List<Cuadruplo> propagarConstantes(List<Cuadruplo> cuadruplos) {
        Map<String, Object> constantes = new HashMap<>();
        List<Cuadruplo> resultado = new ArrayList<>();

        for (Cuadruplo c : cuadruplos) {
            String op = c.getOperador();
            String arg1 = c.getArg1();
            String arg2 = c.getArg2();
            String res = c.getResultado();

            // Si es asignación de constante, guardarla
            if (op.equals("=") && esConstante(arg1)) {
                constantes.put(res, arg1);
                resultado.add(c);
            }
            // Si es operación aritmética con constantes, evaluarla
            else if (esOperadorAritmetico(op)) {
                Object val1 = constantes.getOrDefault(arg1, arg1);
                Object val2 = constantes.getOrDefault(arg2, arg2);

                // Si ambos son constantes numéricas, evaluar
                if (esConstante(val1.toString()) && esConstante(val2.toString())) {
                    try {
                        int v1 = Integer.parseInt(val1.toString());
                        int v2 = Integer.parseInt(val2.toString());
                        int resultadoCalc = evaluarOperacion(op, v1, v2);

                        // Reemplazar por asignación directa
                        resultado.add(new Cuadruplo("=", String.valueOf(resultadoCalc), null, res));
                        constantes.put(res, String.valueOf(resultadoCalc));

                        System.out.println("OPTIMIZACION: Propagación de constantes - " +
                                arg1 + " " + op + " " + arg2 + " = " + resultadoCalc);
                    } catch (NumberFormatException e) {
                        resultado.add(c);
                    }
                } else {
                    resultado.add(c);
                }
            } else {
                resultado.add(c);
            }
        }

        return resultado;
    }

    /**
     * Eliminación de código muerto: remueve cuádruplos cuyos resultados nunca se
     * usan
     */
    private static List<Cuadruplo> eliminarCodigoMuerto(List<Cuadruplo> cuadruplos) {
        Set<String> usados = new HashSet<>();
        List<Cuadruplo> resultado = new ArrayList<>();

        // Primera pasada: identificar qué variables/temporales se usan
        for (Cuadruplo c : cuadruplos) {
            if (c.getArg1() != null && !c.getArg1().equals("_")) {
                usados.add(c.getArg1());
            }
            if (c.getArg2() != null && !c.getArg2().equals("_")) {
                usados.add(c.getArg2());
            }
        }

        // Segunda pasada: mantener solo cuádruplos necesarios
        for (Cuadruplo c : cuadruplos) {
            String res = c.getResultado();

            // Mantener si:
            // 1. El resultado es una variable (no temporal) - asignaciones importantes
            // 2. El resultado es un temporal que se usa después
            // 3. Es una operación sin resultado específico

            boolean esVariable = res != null && !res.startsWith("_t");
            boolean temporalUsado = res != null && res.startsWith("_t") && usados.contains(res);

            if (esVariable || temporalUsado || res == null) {
                resultado.add(c);
            } else {
                System.out.println("OPTIMIZACION: Código muerto eliminado - " + c);
            }
        }

        return resultado;
    }

    /**
     * Verifica si un string representa una constante numérica
     */
    private static boolean esConstante(String valor) {
        if (valor == null)
            return false;
        try {
            Integer.parseInt(valor);
            return true;
        } catch (NumberFormatException e) {
            try {
                Float.parseFloat(valor);
                return true;
            } catch (NumberFormatException e2) {
                return false;
            }
        }
    }

    /**
     * Verifica si es un operador aritmético
     */
    private static boolean esOperadorAritmetico(String op) {
        return op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/");
    }

    /**
     * Evalúa una operación aritmética
     */
    private static int evaluarOperacion(String op, int v1, int v2) {
        switch (op) {
            case "+":
                return v1 + v2;
            case "-":
                return v1 - v2;
            case "*":
                return v1 * v2;
            case "/":
                return v2 != 0 ? v1 / v2 : 0;
            default:
                return 0;
        }
    }
}
