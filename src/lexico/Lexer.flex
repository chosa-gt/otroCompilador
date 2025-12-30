package lexico;

import java_cup.runtime.*;
import sintactico.sym;

%%

%class Lexer
%public
%unicode
%line
%column
%cup

%{
    // Código Java incrustado, si se necesita
%}

// Definición de expresiones regulares
DIGITO = [0-9]
LETRA = [a-zA-Z]
ID = {LETRA}({LETRA}|{DIGITO}|_)*
ENTERO = {DIGITO}+
BLANCO = [ \t\r\n]+
COMENTARIO_LINEA = "//".*
COMENTARIO_BLOQUE = "/*" [^*]* ("*"+ [^*/] [^*]*)* "*"+ "/"
L_STRING = \"[^\"]*\"
L_CHAR = '[^']'
L_FLOAT = {DIGITO}+\.{DIGITO}+

%%

// Reglas léxicas

"int"       { return new Symbol(sym.INT, yyline, yycolumn, yytext()); }
"byte"      { return new Symbol(sym.BYTE, yyline, yycolumn, yytext()); }
"short"     { return new Symbol(sym.SHORT, yyline, yycolumn, yytext()); }
"long"      { return new Symbol(sym.LONG, yyline, yycolumn, yytext()); }
"float"     { return new Symbol(sym.FLOAT, yyline, yycolumn, yytext()); }
"double"    { return new Symbol(sym.DOUBLE, yyline, yycolumn, yytext()); }
"boolean"   { return new Symbol(sym.BOOLEAN, yyline, yycolumn, yytext()); }
"char"      { return new Symbol(sym.CHAR, yyline, yycolumn, yytext()); }
"public"    { return new Symbol(sym.PUBLIC, yyline, yycolumn, yytext()); }
"class"     { return new Symbol(sym.CLASS, yyline, yycolumn, yytext()); }
"static"    { return new Symbol(sym.STATIC, yyline, yycolumn, yytext()); }
"void"      { return new Symbol(sym.VOID, yyline, yycolumn, yytext()); }
"main"      { return new Symbol(sym.MAIN, yyline, yycolumn, yytext()); }
"String"    { return new Symbol(sym.STRING, yyline, yycolumn, yytext()); }

"true"      { return new Symbol(sym.TRUE, yyline, yycolumn, yytext()); }
"false"     { return new Symbol(sym.FALSE, yyline, yycolumn, yytext()); }

{ID}        { return new Symbol(sym.ID, yyline, yycolumn, yytext()); }
{L_FLOAT}   { return new Symbol(sym.NUM_FLOAT, yyline, yycolumn, Float.parseFloat(yytext())); }
{ENTERO}    { return new Symbol(sym.NUM, yyline, yycolumn, Integer.parseInt(yytext())); }
{L_STRING}  { return new Symbol(sym.L_STRING, yyline, yycolumn, yytext().substring(1, yytext().length()-1)); }
{L_CHAR}    { return new Symbol(sym.L_CHAR, yyline, yycolumn, yytext().charAt(1)); }

"="         { return new Symbol(sym.IGUAL, yyline, yycolumn, yytext()); }
";"         { return new Symbol(sym.PUNTO_COMA, yyline, yycolumn, yytext()); }
"{"         { return new Symbol(sym.LLAVE_A, yyline, yycolumn, yytext()); }
"}"         { return new Symbol(sym.LLAVE_C, yyline, yycolumn, yytext()); }
"("         { return new Symbol(sym.PAR_A, yyline, yycolumn, yytext()); }
")"         { return new Symbol(sym.PAR_C, yyline, yycolumn, yytext()); }
"["         { return new Symbol(sym.COR_A, yyline, yycolumn, yytext()); }
"]"         { return new Symbol(sym.COR_C, yyline, yycolumn, yytext()); }
"+"         { return new Symbol(sym.MAS, yyline, yycolumn, yytext()); }
"-"         { return new Symbol(sym.MENOS, yyline, yycolumn, yytext()); }
"*"         { return new Symbol(sym.POR, yyline, yycolumn, yytext()); }
"/"         { return new Symbol(sym.DIV, yyline, yycolumn, yytext()); }

{BLANCO}    { /* Ignorar espacios */ }
{COMENTARIO_LINEA} { /* Ignorar comentarios de linea */ }
{COMENTARIO_BLOQUE} { /* Ignorar comentarios de bloque */ }

// Error fallback
.           { 
                System.err.println("Error léxico: " + yytext() + " en línea " + (yyline+1) + ", columna " + (yycolumn+1));
                util.ManejadorErrores.agregar("Léxico", "Caracter inesperado: " + yytext(), yyline + 1, yycolumn + 1);
            }
