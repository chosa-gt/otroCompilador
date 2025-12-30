package main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;

public class Main extends JFrame {

    private JTextArea txtEditor;
    private JTextArea txtLineas; // Area para numeros de linea
    private JTextArea txtConsola;
    private JTable tablaSimbolos;
    private JTable tablaErrores;
    private DefaultTableModel modeloSimbolos;
    private DefaultTableModel modeloErrores;
    private DefaultTableModel modeloCuadruplos;
    private JTable tablaCuadruplos;

    public Main() {
        setTitle("Compilador - Proyecto Final");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        // --- Menú Superior ---
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);

        JMenu menuCompilar = new JMenu("Ejecutar");
        JMenuItem itemCompilar = new JMenuItem("Compilar");
        itemCompilar.addActionListener(e -> ejecutarCompilacion());
        menuCompilar.add(itemCompilar);

        JMenu menuAcercaDe = new JMenu("Acerca de");
        JMenuItem itemInfo = new JMenuItem("Información del Autor");
        itemInfo.addActionListener(e -> mostrarAcercaDe());
        menuAcercaDe.add(itemInfo);

        menuBar.add(menuArchivo);
        menuBar.add(menuCompilar);
        menuBar.add(menuAcercaDe);
        setJMenuBar(menuBar);

        // --- Panel Principal (Split: Editor / Resultados) ---
        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPrincipal.setResizeWeight(0.6); // 60% para editor

        // 1. Editor de Código
        txtEditor = new JTextArea();
        txtEditor.setFont(new Font("Monospaced", Font.PLAIN, 14));
        txtEditor.setText(
                "// Escribe tu codigo aqui...\npublic class Ejemplo {\n    public static void main(String[] args) {\n        int x = 10;\n        int y = 5;\n        @ // error lexico de prueba \n    }\n}");
        JScrollPane scrollEditor = new JScrollPane(txtEditor);
        scrollEditor.setBorder(BorderFactory.createTitledBorder("Editor de Código Fuente"));

        // --- Numeros de Linea ---
        txtLineas = new JTextArea("1");
        txtLineas.setFont(new Font("Monospaced", Font.PLAIN, 14));
        txtLineas.setBackground(Color.LIGHT_GRAY);
        txtLineas.setEditable(false);
        txtLineas.setFocusable(false); // No recibir foco
        txtLineas.setHighlighter(null); // No permitir seleccion
        txtLineas.setMargin(new Insets(0, 5, 0, 5)); // Margen interno

        // Listener para cambios
        txtEditor.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizarNumerosLinea();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizarNumerosLinea();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizarNumerosLinea();
            }
        });

        scrollEditor.setRowHeaderView(txtLineas);
        actualizarNumerosLinea(); // Inicializar
        splitPrincipal.setTopComponent(scrollEditor);

        // 2. Panel de Resultados (Pestañas)
        JTabbedPane tabResultados = new JTabbedPane();

        // Pestaña Consola
        txtConsola = new JTextArea();
        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtConsola.setForeground(Color.BLUE);
        JScrollPane scrollConsola = new JScrollPane(txtConsola);
        tabResultados.addTab("Consola", scrollConsola);

        // Pestaña Tabla de Símbolos
        modeloSimbolos = new DefaultTableModel();
        modeloSimbolos.addColumn("ID");
        modeloSimbolos.addColumn("Tipo");
        modeloSimbolos.addColumn("Valor");
        modeloSimbolos.addColumn("Línea");
        tablaSimbolos = new JTable(modeloSimbolos);
        JScrollPane scrollSimbolos = new JScrollPane(tablaSimbolos);
        tabResultados.addTab("Tabla de Símbolos", scrollSimbolos);

        // Pestaña Tabla de Errores
        modeloErrores = new DefaultTableModel();
        modeloErrores.addColumn("Tipo Error");
        modeloErrores.addColumn("Mensaje");
        modeloErrores.addColumn("Línea");
        modeloErrores.addColumn("Columna");
        tablaErrores = new JTable(modeloErrores);
        tablaErrores.setForeground(Color.RED);
        JScrollPane scrollErrores = new JScrollPane(tablaErrores);
        tabResultados.addTab("Tabla de Errores", scrollErrores);

        // Pestaña Codigo Intermedio
        modeloCuadruplos = new DefaultTableModel();
        modeloCuadruplos.addColumn("Operador");
        modeloCuadruplos.addColumn("Arg 1");
        modeloCuadruplos.addColumn("Arg 2");
        modeloCuadruplos.addColumn("Resultado");
        tablaCuadruplos = new JTable(modeloCuadruplos);
        tablaCuadruplos.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollCuadruplos = new JScrollPane(tablaCuadruplos);
        tabResultados.addTab("Código Intermedio", scrollCuadruplos);

        splitPrincipal.setBottomComponent(tabResultados);
        add(splitPrincipal, BorderLayout.CENTER);
    }

    private void actualizarNumerosLinea() {
        int lineas = txtEditor.getLineCount();
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= lineas; i++) {
            sb.append(i).append("\n");
        }
        txtLineas.setText(sb.toString());
    }

    private void ejecutarCompilacion() {
        // Limpiar tablas y consola
        txtConsola.setText("");
        modeloSimbolos.setRowCount(0);
        modeloErrores.setRowCount(0);
        modeloCuadruplos.setRowCount(0);

        String codigoFuente = txtEditor.getText();
        txtConsola.append("Iniciando compilación...\n");

        try {
            // 0. Limpiar tablas estáticas
            util.TablaSimbolos.limpiar();
            util.ManejadorErrores.limpiar();
            backend.GeneradorCodigo.limpiar();

            // 1. Crear el Lexer con el contenido del editor
            lexico.Lexer lexer = new lexico.Lexer(new java.io.StringReader(codigoFuente));

            // 2. Crear el Parser con el Lexer
            sintactico.Parser parser = new sintactico.Parser(lexer);

            // 3. Ejecutar el análisis
            try {
                parser.parse();
            } catch (Exception ex) {
                // Capturar errores fatales si ocurren, pero continuar para mostrar tabla
                System.err.println("Excepción durante parsing: " + ex.getMessage());
            }

            txtConsola.append("¡Proceso de compilación terminado!\n");

            // 4. Poblar la Tabla de Símbolos en la GUI
            for (util.Simbolo s : util.TablaSimbolos.simbolos) {
                modeloSimbolos.addRow(new Object[] { s.getId(), s.getTipo(), s.getValor(), s.getLinea() });
            }

            // 5. Poblar la Tabla de Errores en la GUI
            if (util.ManejadorErrores.errores.isEmpty()) {
                txtConsola.append(">> No se encontraron errores.\n");
            } else {
                txtConsola.append(">> Se encontraron " + util.ManejadorErrores.errores.size() + " errores.\n");
                for (util.ErrorCompilador err : util.ManejadorErrores.errores) {
                    modeloErrores
                            .addRow(new Object[] { err.getTipo(), err.getMensaje(), err.getLinea(), err.getColumna() });
                }
            }

            // 6. Poblar la Tabla de Cuadruplos
            if (backend.GeneradorCodigo.obtenerTodos().isEmpty()) {
                txtConsola.append(">> No se generó código intermedio.\n");
            } else {
                txtConsola
                        .append(">> Se generaron " + backend.GeneradorCodigo.obtenerTodos().size() + " cuádruplos.\n");
                for (backend.Cuadruplo c : backend.GeneradorCodigo.obtenerTodos()) {
                    modeloCuadruplos
                            .addRow(new Object[] { c.getOperador(), c.getArg1(), c.getArg2(), c.getResultado() });
                }
            }

        } catch (Exception e) {
            txtConsola.append("Error fatal durante la compilación:\n" + e.getMessage() + "\n");
            e.printStackTrace();
        }
    }

    private void mostrarAcercaDe() {
        String html = "<html><body style='font-family: sans-serif; width: 300px;'>" +
                "<h2>Compilador Java (CUP/JFlex)</h2>" +
                "<p><b>Autor:</b> Daniel Casasola</p>" +
                "<p><b>Universidad:</b> Universidad de San Carlos de Guatemala - CUNOR -</p>" +
                "<p><b>Tecnologías usadas:</b><br>" +
                "&nbsp;&nbsp;&bull; Java (Swing)<br>" +
                "&nbsp;&nbsp;&bull; JFlex (Análisis Léxico)<br>" +
                "&nbsp;&nbsp;&bull; CUP (Análisis Sintáctico / Semántico)<br>" +
                "&nbsp;&nbsp;&bull; Código Intermedio (Cuádruplos)</p>" +
                "<p><b>Repositorio GitHub:</b><br>" +
                "<a href='https://github.com/chosa-gt/otroCompilador.git'>https://github.com/chosa-gt/otroCompilador.git</a></p>"
                +
                "</body></html>";

        JEditorPane ep = new JEditorPane("text/html", html);
        ep.setEditable(false);
        ep.setOpaque(true);
        ep.setBackground(UIManager.getColor("Panel.background"));

        JScrollPane sp = new JScrollPane(ep);
        sp.setPreferredSize(new Dimension(400, 300));
        sp.setBorder(null);

        JOptionPane.showMessageDialog(this, sp, "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
