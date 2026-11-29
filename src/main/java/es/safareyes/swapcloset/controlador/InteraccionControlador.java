package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.servicio.InteraccionServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class InteraccionControlador {

    private final InteraccionServicio interaccionServicio;

    @GetMapping("/solicitudes/{id}/mensajes")
    public Page<MensajeResponse> listarMensajes(@PathVariable Long id, @PageableDefault(size = 20) Pageable pageable) {
        return interaccionServicio.listarMensajes(id, pageable);
    }

    @PostMapping("/solicitudes/{id}/mensajes")
    public ResponseEntity<MensajeResponse> enviarMensaje(@PathVariable Long id, @Valid @RequestBody MensajeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interaccionServicio.enviarMensaje(id, req));
    }

    @PostMapping("/solicitudes/{id}/valoraciones")
    public ResponseEntity<ValoracionResponse> valorar(@PathVariable Long id, @Valid @RequestBody ValoracionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interaccionServicio.valorar(id, req));
    }

    @GetMapping("/notificaciones")
    public Page<NotificacionResponse> listarNotificaciones(
            @RequestParam(required = false) Boolean leida,
            @PageableDefault(size = 15) Pageable pageable) {
        return interaccionServicio.listarNotificaciones(leida, pageable);
    }

    @PatchMapping("/notificaciones/{id}/leida")
    public ResponseEntity<Void> marcarLeida(@PathVariable Long id) {
        interaccionServicio.marcarNotificacionLeida(id);
        return ResponseEntity.noContent().build();
    }
}