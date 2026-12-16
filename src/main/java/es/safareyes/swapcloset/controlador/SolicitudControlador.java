package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.request.SolicitudRequest;
import es.safareyes.swapcloset.dto.response.SolicitudResponse;
import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.servicio.SolicitudServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Tag(name = "Solicitudes", description = "Pedir prendas en intercambio o préstamo")
@RestController
@RequestMapping("/api/v1/solicitudes")
@RequiredArgsConstructor
public class SolicitudControlador {

    private final SolicitudServicio solicitudServicio;

    // POST /api/v1/solicitudes -> pedir una prenda en intercambio o préstamo (201)
    @Operation(summary = "Pedir una prenda en intercambio o en préstamo")
    @PostMapping
    @PreAuthorize("hasAnyAuthority('USUARIO', 'ADMIN')")
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody SolicitudRequest datos) {
        SolicitudResponse solicitud = solicitudServicio.crear(datos);
        URI ubicacion = URI.create("/api/v1/solicitudes/" + solicitud.id());
        return ResponseEntity.created(ubicacion).body(solicitud);
    }

    // GET /api/v1/solicitudes?bandeja=enviadas&estado=PENDIENTE
    // bandeja: "enviadas" (las que yo pido) o "recibidas" (las que me piden a mí). Por defecto: recibidas
    // estado: opcional, para filtrar (PENDIENTE, ACEPTADA...)
    @Operation(summary = "Ver mis solicitudes enviadas o recibidas")
    @GetMapping
    public List<SolicitudResponse> listar(@RequestParam(defaultValue = "recibidas") String bandeja,
                                          @RequestParam(required = false) EstadoSolicitud estado) {
        return solicitudServicio.listar(bandeja, estado);
    }

    // PATCH /api/v1/solicitudes/5/estado?estado=ACEPTADA
    // Sirve para aceptar, rechazar, cancelar o finalizar
    @Operation(summary = "Cambiar el estado: aceptar, rechazar, cancelar o finalizar")
    @PatchMapping("/{id}/estado")
    public SolicitudResponse cambiarEstado(@PathVariable Long id, @RequestParam EstadoSolicitud estado) {
        return solicitudServicio.cambiarEstado(id, estado);
    }
}