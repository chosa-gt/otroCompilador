package backend;

public class Cuadruplo {
    private String operador;
    private String arg1;
    private String arg2;
    private String resultado;

    public Cuadruplo(String operador, String arg1, String arg2, String resultado) {
        this.operador = operador;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.resultado = resultado;
    }

    public String getOperador() {
        return operador;
    }

    public String getArg1() {
        return arg1;
    }

    public String getArg2() {
        return arg2;
    }

    public String getResultado() {
        return resultado;
    }

    @Override
    public String toString() {
        return String.format("%-10s %-10s %-10s %-10s", operador,
                (arg1 != null ? arg1 : "_"),
                (arg2 != null ? arg2 : "_"),
                (resultado != null ? resultado : "_"));
    }
}
