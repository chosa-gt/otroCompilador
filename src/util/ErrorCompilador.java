package util;

public class ErrorCompilador {
    private String tipo; // "Léxico", "Sintáctico", "Semántico"
    private String mensaje;
    private int linea;
    private int columna;

    public ErrorCompilador(String tipo, String mensaje, int linea, int columna) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.linea = linea;
        this.columna = columna;
    }

    public String getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
