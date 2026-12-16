package es.safareyes.swapcloset.almacenamiento;

import es.safareyes.swapcloset.excepcion.FicheroNoValidoException;
import es.safareyes.swapcloset.excepcion.RecursoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

// Todo lo que tiene que ver con el disco (guardar, leer y borrar fotos) está aquí y solo aquí
@Slf4j
@Service
public class AlmacenamientoServicio {

    private static final List<String> TIPOS_PERMITIDOS = List.of("image/jpeg", "image/png", "image/webp");
    private static final List<String> EXTENSIONES_PERMITIDAS = List.of("jpg", "jpeg", "png", "webp");

    // Carpeta donde se guardan las fotos (app.storage.dir del application.yml)
    @Value("${app.storage.dir}")
    private String carpeta;

    // Guarda la foto en disco con un nombre nuevo y devuelve ese nombre
    public String guardar(MultipartFile archivo) {
        // 1. Comprobar el tipo. Algunos programas (como Postman) mandan las imágenes
        //    como "application/octet-stream" (fichero genérico): en ese caso decide la extensión
        String tipo = archivo.getContentType();
        boolean esImagen = tipo != null && TIPOS_PERMITIDOS.contains(tipo);
        boolean esGenerico = tipo == null || tipo.equals("application/octet-stream");
        if (!esImagen && !esGenerico) {
            throw new FicheroNoValidoException("Solo se permiten imágenes JPG, PNG o WEBP");
        }

        // 2. Comprobar la extensión del nombre (.jpg, .png...)
        String extension = obtenerExtension(archivo.getOriginalFilename());
        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new FicheroNoValidoException("Solo se permiten imágenes JPG, PNG o WEBP");
        }

        // 3. Nombre nuevo con UUID (nunca el nombre original)
        String nombreEnDisco = UUID.randomUUID() + "." + extension;

        // 4. Copiar el fichero a la carpeta (si no existe, se crea)
        try {
            Path rutaCarpeta = Paths.get(carpeta);
            Files.createDirectories(rutaCarpeta);
            Files.copy(archivo.getInputStream(), rutaCarpeta.resolve(nombreEnDisco));
        } catch (IOException e) {
            throw new RuntimeException("No se ha podido guardar la imagen", e);
        }

        log.info("Foto guardada en disco: {}", nombreEnDisco);
        return nombreEnDisco;
    }

    // El tipo de la imagen según su extensión (para guardarlo en la BD y descargarla bien)
    public String tipoSegunExtension(String nombreFichero) {
        String extension = obtenerExtension(nombreFichero);
        if (extension.equals("png")) {
            return "image/png";
        }
        if (extension.equals("webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    // Devuelve el fichero para poder descargarlo
    public Resource cargar(String nombreEnDisco) {
        Path ruta = Paths.get(carpeta).resolve(nombreEnDisco);
        Resource recurso = new FileSystemResource(ruta);
        if (!recurso.exists()) {
            throw new RecursoNoEncontradoException("La imagen no está en el disco");
        }
        return recurso;
    }

    // Borra el fichero del disco (si no existe, no pasa nada)
    public void borrar(String nombreEnDisco) {
        try {
            Files.deleteIfExists(Paths.get(carpeta).resolve(nombreEnDisco));
            log.info("Foto borrada del disco: {}", nombreEnDisco);
        } catch (IOException e) {
            log.warn("No se ha podido borrar la foto {}", nombreEnDisco);
        }
    }

    // De "mi chaqueta.JPG" saca "jpg"
    private String obtenerExtension(String nombre) {
        if (nombre == null || !nombre.contains(".")) {
            return "";
        }
        return nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase();
    }
}