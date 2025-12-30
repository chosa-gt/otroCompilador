package util;

public class Simbolo {
    private String id;
    private String tipo;
    private String valor;
    private int linea;
    private int columna;

    public Simbolo(String id, String tipo, String valor, int linea, int columna) {
        this.id = id;
        this.tipo = tipo;
        this.valor = valor;
        this.linea = linea;
        this.columna = columna;
    }

    public String getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
