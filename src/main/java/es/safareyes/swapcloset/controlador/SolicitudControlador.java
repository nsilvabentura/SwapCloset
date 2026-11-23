package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.servicio.SolicitudServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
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

    @PatchMapping("/{id}/aceptar")
    public SolicitudResponse aceptar(@PathVariable Long id) {
        return solicitudServicio.aceptar(id);
    }

    @PatchMapping("/{id}/rechazar")
    public SolicitudResponse rechazar(@PathVariable Long id) {
        return solicitudServicio.rechazar(id);
    }

    @PatchMapping("/{id}/cancelar")
    public SolicitudResponse cancelar(@PathVariable Long id) {
        return solicitudServicio.cancelar(id);
    }

    @PatchMapping("/{id}/finalizar")
    public SolicitudResponse finalizar(@PathVariable Long id) {
        return solicitudServicio.finalizar(id);
    }
}