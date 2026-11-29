package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.servicio.SolicitudServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/solicitudes")
@RequiredArgsConstructor
public class SolicitudControlador {

    private final SolicitudServicio solicitudServicio;

    @PostMapping
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody SolicitudRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitudServicio.crear(req));
    }

    @GetMapping("/enviadas")
    public List<SolicitudResponse> enviadas() {
        return solicitudServicio.listarEnviadas();
    }

    @GetMapping("/recibidas")
    public List<SolicitudResponse> recibidas() {
        return solicitudServicio.listarRecibidas();
    }

    @PatchMapping("/{id}/estado")
    public SolicitudResponse cambiarEstado(@PathVariable Long id, @RequestParam EstadoSolicitud estado) {
        return solicitudServicio.cambiarEstado(id, estado);
    }
}