package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.EstadoUso;
import es.safareyes.swapcloset.entidad.Modalidad;
import es.safareyes.swapcloset.servicio.PrendaServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/prendas")
@RequiredArgsConstructor
public class PrendaControlador {

    private final PrendaServicio prendaServicio;

    @GetMapping
    public Page<PrendaResponse> buscarCatalogo(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String talla,
            @RequestParam(required = false) EstadoUso estadoUso,
            @RequestParam(required = false) Modalidad modalidad,
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) Long estiloId,
            @PageableDefault(size = 10, sort = "creadoEn") Pageable pageable) {

        return prendaServicio.buscarCatalogo(categoriaId, talla, estadoUso, modalidad, ciudad, estiloId, pageable);
    }

    @GetMapping("/{id}")
    public PrendaResponse detalle(@PathVariable Long id) {
        return prendaServicio.obtenerDetalle(id);
    }

    @PostMapping
    public ResponseEntity<PrendaResponse> crear(@Valid @RequestBody PrendaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prendaServicio.crear(req));
    }

    @PutMapping("/{id}")
    public PrendaResponse actualizar(@PathVariable Long id, @Valid @RequestBody PrendaRequest req) {
        return prendaServicio.actualizar(id, req);
    }

    @PatchMapping("/{id}/publicar")
    public PrendaResponse publicar(@PathVariable Long id) {
        return prendaServicio.publicar(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> retirar(@PathVariable Long id) {
        prendaServicio.retirar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/fotos")
    public ResponseEntity<FotoResponse> subirFoto(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prendaServicio.subirFoto(id, archivo));
    }

    @DeleteMapping("/{id}/fotos/{fotoId}")
    public ResponseEntity<Void> eliminarFoto(@PathVariable Long id, @PathVariable Long fotoId) {
        prendaServicio.eliminarFoto(id, fotoId);
        return ResponseEntity.noContent().build();
    }
}