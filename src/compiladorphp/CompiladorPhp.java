/*Referencias bibliográficas:
https://youtu.be/EagHbAApwxk?si=9bh7cqAQm4ZddlfG
https://chatgpt.com/c/67abff40-f0dc-800d-8b9a-b03b942a37d5
https://youtu.be/XdX7TLdTdbU?si=kpQxm1EWqWcJ-jI6
*/

package compiladorphp;

import java.io.File;

/**
 *
 * @author mariano rojas fallas
 */

public class CompiladorPhp {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        // Obtener la ruta donde se ejecuta el programa
        String carpetaBase = new File("").getAbsolutePath();
        File directorio = new File(carpetaBase);

        System.out.println("Buscando en: " + directorio.getAbsolutePath());

        if (!directorio.exists() || !directorio.isDirectory()) {
            System.out.println("La carpeta no existe o no es un directorio válido.");
            return;
        }
        
        // Buscar un archivo PHP en la carpeta
        File archivoPhp = buscarArchivoPhp(directorio);

        if (archivoPhp != null) {
            String nombreArchivo = archivoPhp.getAbsolutePath();
            String archivoErrores = nombreArchivo.replace(".php", "-errores.log");

            // Leer archivo PHP
            String contenido = GestorArchivos.leerArchivo(nombreArchivo);

            if (contenido != null) {
                // Analizar código PHP
                String errores = AnalizadorLexicoSintactico.analizarCodigo(contenido);

                // Guardar errores en el archivo .log
                GestorArchivos.escribirArchivo(archivoErrores, errores);
                
                System.out.println("Análisis completado. Errores guardados en: " + archivoErrores);
            } else {
                System.out.println("No se pudo leer el archivo.");
            }
        } else {
            System.out.println("No se encontró ningún archivo PHP en la carpeta.");
        }
    }
    
    /**
     * Método para buscar el primer archivo .php dentro de la carpeta especificada.
     * 
     * @param directorio Carpeta donde buscar archivos PHP.
     * @return El primer archivo PHP encontrado o null si no hay archivos PHP.
     */
    private static File buscarArchivoPhp(File directorio) {
        File[] archivos = directorio.listFiles((dir, name) -> name.toLowerCase().endsWith(".php"));
        return (archivos != null && archivos.length > 0) ? archivos[0] : null;
    }
    
}
