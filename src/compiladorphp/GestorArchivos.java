
package compiladorphp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;



/**
 *
 * @author mariano rojas fallas
 */
public class GestorArchivos {
    
     //Método para leer un archivo PHP y cargar su contenido en memoria.
    public static String leerArchivo(String nombreArchivo) {
        // Validar que el archivo tenga la extensión .php
        if (!nombreArchivo.toLowerCase().endsWith(".php")) {
            System.err.println("Error: Solo se permiten archivos con extensión .php.");
            return null;
        }

        StringBuilder contenido = new StringBuilder();
        File archivo = new File(nombreArchivo);

        // Verificar si el archivo existe en el mismo directorio del ejecutable
        if (!archivo.exists()|| !archivo.isFile()) {
            System.err.println("Error: No se encontró el archivo " + nombreArchivo);
            return null;
        }

        // Intenta leer el archivo línea por línea
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                contenido.append(linea).append("\n"); 
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return null;
        }

        return contenido.toString(); // Retorna el contenido del archivo en memoria
    }

    //Método para escribir contenido en un archivo de salida.
    public static void escribirArchivo(String nombreArchivo, String contenido) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nombreArchivo))) {
            bw.write(contenido);
        } catch (IOException e) {
            System.err.println("Error al escribir el archivo: " + e.getMessage());
        }
    }
}
