
package compiladorphp;

import java.util.HashSet;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author mariano rojas fallas
 */
public class AnalizadorLexicoSintactico {
    
    //Método que analiza el código PHP y detecta errores léxicos y sintácticos.
    public static String analizarCodigo(String codigo) {
        StringBuilder errores = new StringBuilder();
        
        String[] lineas = codigo.split("\n");
        String[] lineas2 = codigo.split("\n");
        String[] lineas3 = codigo.split("\n");
        
        Stack<Integer> pilaWhile = new Stack<>();
        
        Stack<Integer> pilaIf = new Stack<>();
        
        
        HashSet<String> variablesDeclaradas = new HashSet<>();

        boolean tieneCierre = false;
        int ultimaLinea = lineas.length; // Número de la última línea
        
        for (int i = 0; i < lineas.length; i++) {
            String linea = lineas[i].trim();
         
            // Verificar la apertura del archivo PHP en la primera línea ignorando los primeros 4 caracteres
            if (i == 0) {
                // Si la línea tiene más de 4 caracteres, ignoramos los primeros 4 y eliminamos espacios en blanco extra
                String primeraLinea = linea.length() > 4 ? linea.substring(4).trim() : linea.trim();

                if (!primeraLinea.startsWith("<?php")) {
                    errores.append("Error 003: Se debe iniciar con la apertura <?php en la primera línea\n");
                } else {
                }
            }

             // Detectar si hay `?>` en una línea que no sea la última
            if (linea.contains("?>")) {
                if (i != ultimaLinea - 1) {
                    errores.append("Error 004: La etiqueta de cierre ?> debe estar en la última línea, encontrada en línea ")
                           .append(i + 1).append("\n");
                } else {
                    tieneCierre = true;
                }
            }
            
            //Código para la solución del Proyecto2
            //*****
            
            // Detectar errores en `if` (verificar paréntesis correctos)
            Pattern patronIf1 = Pattern.compile(".*if\\s*\\(.*\\).*");
            
            // Verificar si la línea contiene "if" pero no está dentro de un comentario
            String lineaSinComentarios = linea.replaceAll("(//|#).*", "").trim(); // Elimina comentarios al final de la línea
            

            if (lineaSinComentarios.contains("if")) {  
                if (!patronIf1.matcher(lineaSinComentarios).matches()) {  
                    errores.append("Error 024: Paréntesis faltantes o incorrectos en la línea " + (i + 1) + "\n");  
                }  
            }
            
            //Validación del comando while****x
            
            // Detectar errores en `while` (verificar paréntesis correctos)
            Pattern patronWhile = Pattern.compile(".*while\\s*\\(.*\\).*");
            Pattern patronWhileVacio = Pattern.compile("^\\s*while\\s*\\(\\s*\\)\\s*\\{?$"); // Detectar 'while' con paréntesis vacíos****x
            //****x
            
            //****x
            if (lineaSinComentarios.contains("while")) {  
                if (!patronWhile.matcher(lineaSinComentarios).matches()) {  
                    errores.append("Error 024: Paréntesis faltantes o incorrectos en la línea " + (i + 1) + "\n");  
                }  
            }
            
            String linea3 = lineas3[i].trim();
            if (linea3.length() > 4) linea3 = linea3.substring(4).trim(); // Ignorar primeros 4 caracteres

            if (patronWhileVacio.matcher(linea3).matches()) {
                errores.append("Error 034: La condición del while en línea ").append(i + 1).append(" está vacía.\n");
            }
             
            
            if (lineaSinComentarios.contains("while") && !lineaSinComentarios.contains("{")) {
                errores.append("Error 033: Falta llave de apertura en el 'while' en línea ").append(i + 1).append("\n");
            } 
            
            //Verificar llave de cierre para el comando while
            if (lineaSinComentarios.contains("while") && lineaSinComentarios.contains("{")) {
                pilaWhile.push(i + 1); // Guardar línea con apertura
            }
           
            // Si hay una llave de cierre en esta línea
            if (lineaSinComentarios.contains("}")) {
                if (!pilaWhile.isEmpty()) {
                    pilaWhile.pop(); // Cierra el último bloque while
                }
            }
             
            //****x
          
            // Validación de llave de apertura { en else
            if (lineaSinComentarios.contains("else") && !lineaSinComentarios.contains("{")) { 
                    errores.append("Error 029: Falta llave de apertura en el 'else' en la línea " + (i + 1) + "\n");        
            }
            
            //Verificar llave de cierre para los comandos if y else
            
            if (lineaSinComentarios.contains("{")) {
                    pilaIf.push(i + 1); // Guardamos la línea de apertura
                }
            
            // Detectar cierre de bloque
            if (lineaSinComentarios.contains("}")) {
                if (!pilaIf.isEmpty()) {
                    pilaIf.pop(); // Cerramos el bloque más reciente
                }
            }
               
            // Verificar si la línea contiene un comentario antes de analizar 
            if (linea.contains("//") || linea.contains("#")) {
                boolean comentarioInvalido = false;
                
                String antesDelComentario = linea.split("//|#")[0].trim();
                String comentario = linea.contains("//") ? linea.substring(linea.indexOf("//")).trim() :
                                    linea.contains("#") ? linea.substring(linea.indexOf("#")).trim() : "";

                // Detectar si el comentario desactiva una llave de cierre necesaria
                if (comentario.matches("^(//|#)\\s*\\}.*")) {
                    comentarioInvalido = true;
                }

                // Detectar si el comentario está dentro de estructuras de control (`if`, `for`, `while`, `switch`, `case`)
                if (linea.matches("^\\s*//\\s*(|class|function|if|while|echo|else|return|null|continue|public|implode|false|true|array_rand|"
                        + "str_repeat|strlen|str_split|strtolower|trim|readline|ctype_alpha|in_array|strpos)\\b.*")) {
                comentarioInvalido = true;
                }
                
                // Detectar uso de comentario # que reemplaza una llave de apertura en estructuras de control
                if (linea.matches(".*\\b(|class|function|if|while|echo|else|return|null|continue|public|implode|false|true|array_rand|"
                        + "str_repeat|strlen|str_split|strtolower|trim|readline|ctype_alpha|in_array|strpos)\\s*\\(.*\\)\\s*#.*")) {
                    comentarioInvalido = true;
                }
               
                // Detectar si el comentario está interrumpiendo una estructura de control o expresión lógica
                if (linea.matches("^\\s*//\\s*\\w+\\s*\\(.*\\).*")) {
                    comentarioInvalido = true;
                }

                // Detectar si el comentario está en medio de una asignación o expresión sin punto y coma final
                if (linea.matches(".*=.*//.*") && !linea.matches(".*=.*;\\s*//.*") && !linea.contains("||") && !linea.contains("&&")) {
                    comentarioInvalido = true;
                }

                // Detectar comentarios en medio de expresiones booleanas
                if (linea.matches(".*(\\|\\||&&)\\s*//.*")) {
                    comentarioInvalido = true;
                }

                // Detectar comentarios dentro de listas, arreglos u objetos
                if (linea.matches(".*[\\{\\[]\\s*//.*") && !linea.matches(".*[\\{\\[]\\s*//.*[\\}\\]].*")) {
                    comentarioInvalido = true;
                }

                // Detectar comentarios en medio de declaraciones de variables
                if (linea.matches(".*\\b(int|double|String|char|boolean)\\s+\\w+\\s*//.*")) {
                    comentarioInvalido = true;
                }
                
                // Detectar mal uso de `#` como comentario en medio de asignaciones
                if (linea.contains("#")) {
                    // Detectar si el `#` aparece después de un `=` (asignación) y antes de un punto y coma, lo cual es incorrecto
                    if (linea.matches(".*=.*#.*;.*")) {
                        comentarioInvalido = true;
                    }
                }

                if (comentarioInvalido) {
                    errores.append("Error 011: Comentario en lugar inválido en línea ")
                           .append(i + 1).append("\n");
                }
            }
                        
            //Detectar variables mal declaradas 
            if (linea.contains("$")) {
                String[] palabras = linea.split("\\s+"); // Divide en palabras por espacios
                for (String palabra : palabras) {
                    if (palabra.startsWith("$")) {
                        if (palabra.length() > 1) {
                            char primerChar = palabra.charAt(1);
                            if (!Character.isLetter(primerChar) && primerChar != '_') {
                                errores.append("Error 007: Variable mal formada en línea ")
                                       .append(i + 1).append("\n");
                            }
                        }
                    }
                }
            }
            
            // Validar asignaciones vacías***
            if (linea.matches(".*\\$[a-zA-Z_][a-zA-Z0-9_]*\\s*=\\s*(;|$)")) {
                errores.append("Error 008: Asignación vacía en línea ")
                       .append(i + 1).append("\n");
            }

            // Detectar declaración de variables (soportando variables sin valor asignado)***
            Pattern patronDeclaracion = Pattern.compile("\\$(\\w+)\\s*=\\s*(.*?);?");
            Matcher matcherDeclaracion = patronDeclaracion.matcher(linea);
            while (matcherDeclaracion.find()) {
                String nombreVariable = matcherDeclaracion.group(1);
                variablesDeclaradas.add(nombreVariable); // Registrar variable como declarada
            }

            // Detectar uso de variables sin declaración previa***
            Pattern patronUso = Pattern.compile("\\$(\\w+)");
            Matcher matcherUso = patronUso.matcher(linea);
            while (matcherUso.find()) {
                String nombreVariableUsada = matcherUso.group(1);

                // Verificar si la variable no ha sido declarada previamente
                if (!variablesDeclaradas.contains(nombreVariableUsada) && !linea.contains("$" + nombreVariableUsada + ";")) {
                    errores.append("Error 009: Uso de variable no declarada '")
                           .append(nombreVariableUsada).append("' en línea ")
                           .append(i + 1).append("\n");
                }
            }
             
            //Detectar palabras reservadas usadas incorrectamente
            String[] reservadas = {
                "class", "function", "if", "while", "echo", "else", "return", "null", "continue", "public", "implode", "false", "true", "array_rand",
                "str_repeat", "strlen", "str_split", "strtolower ", "trim", "readline", "ctype_alpha", "in_array", "strpos"
            };
            for (String palabra : reservadas) {
                if (linea.matches(".*\\$" + palabra + "\\b.*")) {
                    errores.append("Error 0010: Uso de palabra reservada '")
                           .append(palabra).append("' en línea ").append(i + 1).append("\n");
                }
            }
            
        }
        
        while (!pilaWhile.isEmpty()) {
                int lineaSinCierre = pilaWhile.pop();
                errores.append("Error 035: El bloque 'while' iniciado en la línea ")
                       .append(lineaSinCierre)
                       .append(" no tiene su llave de cierre '}' correspondiente.\n");
            }
        
        // Verificar bloques que quedaron sin cerrar
        while (!pilaIf.isEmpty()) {
            int lineaSinCerrar = pilaIf.pop();
            errores.append("Error 061: Existe un 'bloque' ")
                   .append(" que no tiene su llave de cierre '}' correspondiente.\n");
        }
            
        //Código para la solución del Proyecto2
        
        Pattern patronIfVacio = Pattern.compile("^\\s*if\\s*\\(\\s*\\)\\s*\\{?$"); // Nueva regex para if vacío 
        
        Pattern patronIfSinLlave = Pattern.compile("^\\s*if\\s*\\(.*\\)\\s*$");
       
        Pattern patronEchoCorrecto = Pattern.compile("^\\s*echo\\s+(['\"])(.*?)(\\1)\\s*;\\s*(.*)$"); // echo "texto";
        Pattern patronEchoIncorrecto = Pattern.compile("^\\s*echo\\s*\\(.*\\)\\s*;?$"); // echo() <- Incorrecto
        Pattern patronEchoSinPuntoYComa = Pattern.compile("^\\s*echo\\s+(['\"].*['\"])?\\s*$"); // echo "Hola" <- Falta `;`
        Pattern patronIgnorarImplode = Pattern.compile(".*\\.\\s*implode\\s*\\(.*\\)"); // echo ... . implode(...)

        // Detectar y validar la sintaxis del if 
        for (int i = 0; i < lineas2.length; i++) {
            String linea2 = lineas2[i].trim();
            if (linea2.length() > 4) linea2 = linea2.substring(4).trim(); // Ignorar primeros 4 caracteres
            
            //Detectar 'if' con paréntesis vacíos o solo espacios
            if (patronIfVacio.matcher(linea2).matches()) {
                errores.append("Error 023: La condición del if en línea ").append(i + 1).append(" está vacía.\n");
            }

            //****           
            //Detectar 'if' sin llave de apertura
            if (patronIfSinLlave.matcher(linea2).matches() && (i + 1 >= lineas2.length || !lineas2[i + 1].trim().equals("{"))) {
                errores.append("Error 017: Falta llave '{' en la estructura if en línea ").append(i + 1).append("\n");
            }
            
            // Detectar 'if' con llave de apertura en la misma línea
            if (linea2.matches("^if\\s*\\(.*\\)\\s*\\{\\s*$")) {
                int aperturaIf = i;
                boolean tieneContenido = false;
                int j = i + 1;

                // Recorremos las siguientes líneas hasta encontrar la llave de cierre
                while (j < lineas2.length) {
                    String siguiente = lineas2[j];
                    String sinPrimeros4 = siguiente.length() > 4 ? siguiente.substring(4) : "";
                    String sinComentarios = sinPrimeros4.replaceAll("//.*", "").replaceAll("#.*", "").trim();

                    // Si encontramos la llave de cierre sin contenido previo, es error
                    if (sinComentarios.equals("}")) {
                        if (!tieneContenido) {
                            errores.append("Error 037: El bloque 'if' iniciado en línea ")
                                   .append(aperturaIf + 1)
                                   .append(" está vacío.\n");
                        }
                        break;
                    }

                    // Validar indentación: deben ser 4 espacios tras los primeros 4 caracteres
                    if (!sinPrimeros4.matches("^    .*") && !sinComentarios.isEmpty()) {
                        errores.append("Error 038: Indentación incorrecta en línea ").append(j + 1)
                               .append(". Se esperaban 4 espacios después de los primeros 4 caracteres.\n");
                    }

                    // Si hay código válido, marcamos que hay contenido
                    if (!sinComentarios.isEmpty()) {
                        tieneContenido = true;
                    }

                    j++;
                }
            }
            
            // Detectar 'while' con llave de apertura en la misma línea
            if (linea2.matches("^while\\s*\\(.*\\)\\s*\\{\\s*$")) {
                int aperturaWhile = i;
                boolean tieneContenido = false;
                int j = i + 1;

                // Recorremos las siguientes líneas hasta encontrar la llave de cierre
                while (j < lineas2.length) {
                    String siguiente = lineas2[j];
                    String sinPrimeros4 = siguiente.length() > 4 ? siguiente.substring(4) : "";
                    String sinComentarios = sinPrimeros4.replaceAll("//.*", "").replaceAll("#.*", "").trim();

                    // Si encontramos la llave de cierre sin contenido previo, es error
                    if (sinComentarios.equals("}")) {
                        if (!tieneContenido) {
                            errores.append("Error 039: El bloque 'while' iniciado en línea ")
                                   .append(aperturaWhile + 1)
                                   .append(" está vacío.\n");
                        }
                        break;
                    }

                    // Validar indentación: deben ser 4 espacios tras los primeros 4 caracteres
                    if (!sinPrimeros4.matches("^    .*") && !sinComentarios.isEmpty()) {
                        errores.append("Error 040: Indentación incorrecta en línea ")
                               .append(j + 1)
                               .append(". Se esperaban 4 espacios después de los primeros 4 caracteres.\n");
                    }

                    // Si hay código válido, marcamos que hay contenido
                    if (!sinComentarios.isEmpty()) {
                        tieneContenido = true;
                    }

                    j++;
                }
            }
                                                       
            //***
            //Detectar y validar la sintaxis del echo
            if (patronIgnorarImplode.matcher(linea2).find()) {
                // Verificar si el texto antes de `. implode(...)` está bien cerrado con comillas
                int posImplode = linea2.indexOf(". implode");
                String antesDeImplode = linea2.substring(0, posImplode).trim();

                //Validar si hay al menos un `echo` con un texto inicial bien cerrado
                if (!antesDeImplode.matches("^\\s*echo\\s+[\"'].*[\"']\\s*\\.?$")) {
                    errores.append("Error 025: Uso incorrecto de comillas antes de `. implode(...)` en línea ")
                           .append(i + 1).append(". Verifica el cierre correcto de comillas antes de concatenar.\n");
                }
                
            //Verificar si al final hay punto y coma, aunque tenga implode
            if (!linea2.trim().endsWith(";")) {
                errores.append("Error 070: Falta el `;` al final del `echo` en línea ").append(i + 1).append("\n");
            }
                continue; //Después de ambas validaciones, ya se puede salir
            }
            
            if (patronEchoIncorrecto.matcher(linea2).matches()) {
                errores.append("Error 022: Uso incorrecto de `echo` en línea ").append(i + 1)
               .append(". No debe usar paréntesis.\n");
            }else if (patronEchoSinPuntoYComa.matcher(linea2).matches()) {
                errores.append("Error 041: Falta el `;` al final del `echo` en línea ").append(i + 1).append("\n");
            } else {
                Matcher matcher = patronEchoCorrecto.matcher(linea2);
                if (matcher.find()) {
                    String delimitador = matcher.group(1); // Comilla inicial: ' o "
                    String contenido = matcher.group(2); // Contenido dentro de comillas
                    
                    // Verificar que las comillas dentro del string estén correctamente escapadas
                    boolean comillasIncorrectas = (delimitador.equals("\"") && contenido.contains("'")) ||
                                                  (delimitador.equals("'") && contenido.contains("\""));

                    if (comillasIncorrectas) {
                        errores.append("Error 042: Uso incorrecto de comillas dentro de `echo` en línea ")
                               .append(i + 1).append(". Debe usar el mismo tipo de comillas o escaparlas.\n");
                    }
                }
            }
            
        }
        
        //Código para validar contenido dentro del comando else ****Necesita mejoras
        Pattern patronElseInicio = Pattern.compile("^\\}?\\s*else\\s*\\{\\s*$");

        for (int i = 0; i < lineas2.length; i++) {
            String lineaOriginal = lineas2[i];
            if (lineaOriginal.length() > 4) lineaOriginal = lineaOriginal.substring(4); // Ignorar los primeros 4 caracteres
            String linea2 = lineaOriginal.trim();

            // Detectar línea con "else" y "{" en la misma línea
            if (patronElseInicio.matcher(linea2).matches()) {
                int j = i + 1;
                boolean tieneCodigo = false;

                while (j < lineas2.length) {
                    String dentroOriginal = lineas2[j];
                    String dentro = dentroOriginal.length() > 4 ? dentroOriginal.substring(4).trim() : dentroOriginal.trim();

                    // Si encontramos la llave de cierre, salimos del bloque
                    if (dentro.equals("}")) break;

                    // Si es línea vacía o solo comentario, la ignoramos
                    if (dentro.isEmpty() || dentro.matches("^//.*$") || dentro.matches("^/\\*.*\\*/$")) {
                        j++;
                        continue;
                    }

                    // Si llegamos aquí, hay una línea con código real
                    tieneCodigo = true;
                    break;
                }

                if (!tieneCodigo) {
                    errores.append("Error 031: El bloque 'else' iniciado en la línea ")
                           .append(i + 1)
                           .append(" está vacío o sin líneas de código válidas.\n");
                }

                i = j; // Saltar al final del bloque
            }
        }
        
        // Verificar si falta la etiqueta de cierre `?>`
        if (!tieneCierre) {
            errores.append("Error 001: Falta la etiqueta de cierre ?> en la última línea\n");
        }
        
        // Obtener la primera línea ignorando los primeros 4 caracteres y eliminando espacios en blanco adicionales
        String primeraLinea = lineas[0].length() > 4 ? lineas[0].substring(4).trim() : lineas[0].trim();

        if (!primeraLinea.startsWith("<?php")) { 
            errores.append("Error 002: Falta la etiqueta de apertura <?php en la primera línea\n");
        }
        
        return errores.toString().isEmpty() ? "No se encontraron errores.\n" : errores.toString();
    }
    
}

