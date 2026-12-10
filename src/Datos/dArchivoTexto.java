package Datos;

import Logica.IImprimible;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Exportación en texto plano UTF-8 para cualquier entidad que implemente IImprimible.
 */
public class dArchivoTexto {

    public Path exportar(IImprimible imprimible, Path destino) {
        if (imprimible == null) {
            throw new IllegalArgumentException("No hay ningún documento imprimible seleccionado para exportar.");
        }
        if (destino == null) {
            throw new IllegalArgumentException("Debe seleccionar una ruta válida para guardar el archivo .txt.");
        }
        try {
            Path rutaFinal = asegurarExtensionTxt(destino);
            if (rutaFinal.getParent() != null) {
                Files.createDirectories(rutaFinal.getParent());
            }
            String contenido = imprimible.generarFormatoTexto();
            Files.writeString(rutaFinal, contenido != null ? contenido : "", StandardCharsets.UTF_8);
            return rutaFinal;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo escribir el archivo de texto: " + e.getMessage(), e);
        }
    }

    private Path asegurarExtensionTxt(Path destino) {
        String nombre = destino.getFileName() != null ? destino.getFileName().toString() : "documento.txt";
        if (!nombre.toLowerCase().endsWith(".txt")) {
            return destino.resolveSibling(nombre + ".txt");
        }
        return destino;
    }
}
