# Compilador Java - Documentación Final

## Descripción General

Compilador educativo para un subconjunto de Java que implementa las fases fundamentales de compilación: análisis léxico, sintáctico, semántico y generación de código intermedio.

## Arquitectura del Proyecto

### Estructura de Directorios

```
otroCompilador/
├── src/
│   ├── main/
│   │   └── Main.java                 # GUI principal y orquestador
│   ├── lexico/
│   │   ├── Lexer.flex                # Especificación JFlex
│   │   └── Lexer.java                # Generado por JFlex
│   ├── sintactico/
│   │   ├── Parser.cup                # Especificación CUP
│   │   ├── Parser.java               # Generado por CUP
│   │   └── sym.java                  # Símbolos generados
│   ├── util/
│   │   ├── Simbolo.java              # Estructura de símbolo
│   │   ├── TablaSimbolos.java        # Gestor de símbolos
│   │   ├── ErrorCompilador.java      # Estructura de error
│   │   └── ManejadorErrores.java     # Gestor de errores
│   └── backend/
│       ├── Cuadruplo.java            # Estructura de cuádruplo
│       ├── GeneradorCodigo.java      # Generador de código intermedio
│       └── Optimizador.java          # Optimizador (base creada)
├── lib/
│   ├── java-cup-11b.jar
│   ├── java-cup-11b-runtime.jar
│   └── jflex-full-1.9.1.jar
└── out/                              # Clases compiladas
```

## Fases Implementadas

### Fase 1: Análisis Léxico (JFlex)

**Archivo:** [Lexer.flex](file:///c:/Users/User/Documents/Workspace/otroCompilador/src/lexico/Lexer.flex)

**Tokens Reconocidos:**
- Palabras reservadas: `int`, `byte`, `short`, `long`, `float`, `double`, `boolean`, `char`, `String`, `public`, `class`, `static`, `void`, `main`, `true`, `false`
- Identificadores: `[a-zA-Z_][a-zA-Z0-9_]*`
- Literales numéricos: enteros y flotantes
- Literales de texto: strings (`"..."`) y caracteres (`'c'`)
- Operadores: `=`, `+`, `-`, `*`, `/`
- Delimitadores: `{`, `}`, `(`, `)`, `[`, `]`, `;`
- Comentarios: línea (`//`) y bloque (`/* ... */`)

**Manejo de Errores:**
- Caracteres no reconocidos se reportan con línea y columna exacta

### Fase 2: Análisis Sintáctico (CUP)

**Archivo:** [Parser.cup](file:///c:/Users/User/Documents/Workspace/otroCompilador/src/sintactico/Parser.cup)

**Gramática Soportada:**
```
programa ::= declaracion_clase

declaracion_clase ::= PUBLIC CLASS ID { cuerpo_clase }

cuerpo_clase ::= metodo_main | sentencia_lista

metodo_main ::= PUBLIC STATIC VOID MAIN(String[] ID) { sentencia_lista }

sentencia ::= declaracion_var | asignacion

declaracion_var ::= tipo_dato ID = valor ;

asignacion ::= ID = valor ;

valor ::= TRUE | FALSE | L_STRING | L_CHAR | expresion

expresion ::= expresion + expresion
            | expresion - expresion
            | expresion * expresion
            | expresion / expresion
            | ( expresion )
            | NUM | NUM_FLOAT | ID
```

**Precedencia de Operadores:**
- Multiplicación y división (mayor precedencia)
- Suma y resta (menor precedencia)

**Recuperación de Errores:**
- Modo pánico: sincronización en punto y coma

### Fase 3: Análisis Semántico

**Validaciones Implementadas:**

1. **Validación de Tipos**
   - Verifica compatibilidad entre tipo declarado y valor asignado
   - Ejemplo de error: `int x = "texto";`

2. **Variables Duplicadas**
   - Detecta re-declaraciones en el mismo ámbito
   - Ejemplo de error: `int x = 1; int x = 2;`

3. **Variables No Declaradas**
   - Verifica que las variables usadas existan
   - Ejemplo de error: `y = 10;` sin declarar `y`

4. **Validación de Expresiones**
   - Reconoce temporales generados por expresiones
   - Infiere tipos de operaciones aritméticas

**Tabla de Símbolos:**
- Almacena: ID, Tipo, Valor, Línea, Columna
- Búsqueda por identificador
- Actualización de valores en asignaciones

### Fase 4: Código Intermedio (Cuádruplos)

**Formato de Cuádruplos:**
```
(Operador, Argumento1, Argumento2, Resultado)
```

**Generación Automática:**

Código fuente:
```java
int a = 5;
int b = 3;
int c = a + b;
```

Cuádruplos generados:
```
=    5      _      a
=    3      _      b
+    a      b      _t1
=    _t1    _      c
```

**Temporales:**
- Generación automática: `_t1`, `_t2`, `_t3`, ...
- Reutilización en expresiones complejas

**Ejemplo Complejo:**
```java
int d = (a + b) * 2;
```

Cuádruplos:
```
+    a      b      _t1
*    _t1    2      _t2
=    _t2    _      d
```

## Interfaz Gráfica

### Componentes

1. **Editor de Código**
   - Área de texto con números de línea
   - Fuente monoespaciada
   - Código de ejemplo precargado

2. **Pestaña: Consola**
   - Mensajes del proceso de compilación
   - Conteo de errores y cuádruplos generados

3. **Pestaña: Tabla de Símbolos**
   - Columnas: ID, Tipo, Valor, Línea
   - Muestra variables, métodos, clases y parámetros

4. **Pestaña: Tabla de Errores**
   - Columnas: Tipo Error, Mensaje, Línea, Columna
   - Errores léxicos, sintácticos y semánticos
   - Texto en rojo para fácil identificación

5. **Pestaña: Código Intermedio**
   - Columnas: Operador, Arg 1, Arg 2, Resultado
   - Visualización de cuádruplos generados
   - Fuente monoespaciada para alineación

### Menú

- **Archivo → Salir**: Cierra la aplicación
- **Ejecutar → Compilar**: Inicia el proceso de compilación

## Casos de Prueba

### Caso 1: Programa Básico Válido

```java
public class Basico {
    public static void main(String[] args) {
        int x = 10;
        int y = 20;
    }
}
```

**Resultado Esperado:**
- Sin errores
- 2 símbolos de variables
- 2 cuádruplos de asignación

### Caso 2: Expresiones Aritméticas

```java
public class Aritmetica {
    public static void main(String[] args) {
        int a = 5;
        int b = 3;
        int c = a + b;
        int d = a * b - 2;
    }
}
```

**Resultado Esperado:**
- Sin errores
- 4 símbolos de variables
- 7 cuádruplos (2 asignaciones + 3 operaciones + 2 asignaciones finales)

### Caso 3: Errores Semánticos

```java
public class Errores {
    public static void main(String[] args) {
        int x = "texto";      // Error: tipo incorrecto
        int y = 10;
        int y = 20;           // Error: variable duplicada
        z = 5;                // Error: variable no declarada
    }
}
```

**Resultado Esperado:**
- 3 errores semánticos reportados
- Tabla de errores poblada con detalles

### Caso 4: Tipos de Datos Extendidos

```java
public class Tipos {
    public static void main(String[] args) {
        byte b = 1;
        short s = 100;
        long l = 1000;
        float f = 3.14;
        double d = 2.718;
        boolean flag = true;
        char c = 'A';
        String texto = "Hola";
    }
}
```

**Resultado Esperado:**
- Sin errores
- 8 símbolos con tipos correctos
- 8 cuádruplos de asignación

### Caso 5: Asignaciones Entre Variables

```java
public class Asignaciones {
    public static void main(String[] args) {
        int x = 10;
        int y = x;
        int z = y;
    }
}
```

**Resultado Esperado:**
- Sin errores
- Validación correcta de tipos entre variables
- 3 cuádruplos

## Comando de Compilación y Ejecución

```cmd
java -jar lib/java-cup-11b.jar -destdir src/sintactico -parser Parser -symbols sym src/sintactico/Parser.cup && java -jar lib/jflex-full-1.9.1.jar -d src/lexico src/lexico/Lexer.flex && javac -cp lib/java-cup-11b.jar -d out src/util/*.java src/lexico/Lexer.java src/sintactico/sym.java src/sintactico/Parser.java src/backend/*.java src/main/Main.java && java -cp out;lib/java-cup-11b.jar;lib/java-cup-11b-runtime.jar main.Main
```

## Limitaciones Conocidas

1. **Ámbito único**: No soporta múltiples ámbitos o funciones adicionales
2. **Sin estructuras de control**: No implementa `if`, `while`, `for`
3. **Sin arrays**: No soporta declaración ni uso de arreglos
4. **Optimización**: Clase base creada pero no integrada en GUI
5. **Código objeto**: No genera código ejecutable final

## Tecnologías Utilizadas

- **Lenguaje**: Java
- **Generador Léxico**: JFlex 1.9.1
- **Generador Sintáctico**: CUP 11b
- **GUI**: Java Swing
- **Paradigma**: Orientado a Objetos

## Conclusiones

Este compilador demuestra los conceptos fundamentales de:
- Análisis léxico con reconocimiento de múltiples tipos de tokens
- Análisis sintáctico con gramática libre de contexto
- Análisis semántico con validaciones de tipos y símbolos
- Generación de código intermedio con cuádruplos
- Manejo robusto de errores en todas las fases
- Interfaz gráfica intuitiva para visualización de resultados

El proyecto cumple con los objetivos educativos de comprender el funcionamiento interno de un compilador y puede servir como base para extensiones futuras.
