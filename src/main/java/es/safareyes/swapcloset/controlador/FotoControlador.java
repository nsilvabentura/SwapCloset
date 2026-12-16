package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.response.ArchivoDescarga;
import es.safareyes.swapcloset.servicio.PrendaServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Fotos", description = "Descarga de las fotos de las prendas")
@RestController
@RequestMapping("/api/v1/fotos")
@RequiredArgsConstructor
public class FotoControlador {

    private final PrendaServicio prendaServicio;

    // GET /api/v1/fotos/7 -> devuelve la imagen (público, sin token)
    @Operation(summary = "Descargar una foto por su id (público)")
    @GetMapping("/{id}")
    public ResponseEntity<Resource> descargar(@PathVariable Long id) {
        ArchivoDescarga archivo = prendaServicio.descargarFoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.tipoMime()))
                .body(archivo.fichero());
    }
}