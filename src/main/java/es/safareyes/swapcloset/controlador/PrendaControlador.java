package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.response.FotoResponse;
import es.safareyes.swapcloset.dto.request.PrendaRequest;
import es.safareyes.swapcloset.dto.response.PrendaResponse;
import es.safareyes.swapcloset.entidad.EstadoUso;
import es.safareyes.swapcloset.entidad.Modalidad;
import es.safareyes.swapcloset.servicio.PrendaServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

@Tag(name = "Prendas", description = "Catálogo, publicar prendas y sus fotos")
@RestController
@RequestMapping("/api/v1/prendas")
@RequiredArgsConstructor
public class PrendaControlador {

    private final PrendaServicio prendaServicio;

    // GET /api/v1/prendas?categoriaId=1&talla=M&ciudad=Sevilla&page=0
    // Todos los filtros son opcionales. Salen primero las más nuevas.
    @Operation(summary = "Buscar en el catálogo (filtros opcionales y paginado)")
    @GetMapping
    public Page<PrendaResponse> buscarCatalogo(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String talla,
            @RequestParam(required = false) EstadoUso estadoUso,
            @RequestParam(required = false) Modalidad modalidad,
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) Long estiloId,
            @PageableDefault(size = 10, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable paginacion) {

        return prendaServicio.buscarCatalogo(categoriaId, talla, estadoUso, modalidad, ciudad, estiloId, paginacion);
    }

    // GET /api/v1/prendas/4 -> detalle con fotos y dueña
    @Operation(summary = "Ver el detalle de una prenda con sus fotos")
    @GetMapping("/{id}")
    public PrendaResponse verDetalle(@PathVariable Long id) {
        return prendaServicio.obtenerDetalle(id);
    }

    // POST /api/v1/prendas -> publicar una prenda nueva (se crea en BORRADOR)
    @Operation(summary = "Crear una prenda (empieza en BORRADOR)")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('USUARIO', 'ADMIN')")
    public ResponseEntity<PrendaResponse> crear(@Valid @RequestBody PrendaRequest datos) {
        PrendaResponse prenda = prendaServicio.crear(datos);
        URI ubicacion = URI.create("/api/v1/prendas/" + prenda.id());
        return ResponseEntity.created(ubicacion).body(prenda);
    }

    // PUT /api/v1/prendas/4 -> modificar mi prenda
    @Operation(summary = "Modificar mi prenda")
    @PutMapping("/{id}")
    public PrendaResponse actualizar(@PathVariable Long id, @Valid @RequestBody PrendaRequest datos) {
        return prendaServicio.actualizar(id, datos);
    }

    // PATCH /api/v1/prendas/4/publicar -> pasar de BORRADOR a DISPONIBLE (necesita al menos 1 foto)
    @Operation(summary = "Publicar mi prenda (necesita al menos 1 foto)")
    @PatchMapping("/{id}/publicar")
    public PrendaResponse publicar(@PathVariable Long id) {
        return prendaServicio.publicar(id);
    }

    // DELETE /api/v1/prendas/4 -> retirar la prenda (baja lógica, no se borra de la BD)
    @Operation(summary = "Retirar una prenda (no se borra, pasa a RETIRADA)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> retirar(@PathVariable Long id) {
        prendaServicio.retirar(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/v1/prendas/4/fotos -> subir una foto (en Postman: Body > form-data > archivo)
    @Operation(summary = "Subir una foto a mi prenda (máximo 5, hasta 5 MB)")
    @PostMapping(value = "/{id}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FotoResponse> subirFoto(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) {
        FotoResponse foto = prendaServicio.subirFoto(id, archivo);
        URI ubicacion = URI.create(foto.url());
        return ResponseEntity.created(ubicacion).body(foto);
    }

    // DELETE /api/v1/prendas/4/fotos/9 -> borrar una foto de mi prenda
    @Operation(summary = "Borrar una foto de mi prenda")
    @DeleteMapping("/{id}/fotos/{fotoId}")
    public ResponseEntity<Void> eliminarFoto(@PathVariable Long id, @PathVariable Long fotoId) {
        prendaServicio.eliminarFoto(id, fotoId);
        return ResponseEntity.noContent().build();
    }
}