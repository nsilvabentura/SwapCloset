package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.request.MensajeRequest;
import es.safareyes.swapcloset.dto.response.MensajeResponse;
import es.safareyes.swapcloset.dto.response.NotificacionResponse;
import es.safareyes.swapcloset.dto.request.ValoracionRequest;
import es.safareyes.swapcloset.dto.response.ValoracionResponse;
import es.safareyes.swapcloset.servicio.InteraccionServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Chat, valoraciones y notificaciones")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class InteraccionControlador {

    private final InteraccionServicio interaccionServicio;

    // ---------- CHAT ----------

    // GET /api/v1/solicitudes/5/mensajes?page=0&size=20 -> conversación de una solicitud
    @Operation(summary = "Ver los mensajes del chat de una solicitud (paginado)")
    @GetMapping("/solicitudes/{id}/mensajes")
    public Page<MensajeResponse> listarMensajes(@PathVariable Long id,
                                                @PageableDefault(size = 20) Pageable paginacion) {
        return interaccionServicio.listarMensajes(id, paginacion);
    }

    // POST /api/v1/solicitudes/5/mensajes -> enviar un mensaje (201)
    @Operation(summary = "Enviar un mensaje en el chat de una solicitud")
    @PostMapping("/solicitudes/{id}/mensajes")
    public ResponseEntity<MensajeResponse> enviarMensaje(@PathVariable Long id,
                                                         @Valid @RequestBody MensajeRequest datos) {
        MensajeResponse mensaje = interaccionServicio.enviarMensaje(id, datos);
        URI ubicacion = URI.create("/api/v1/solicitudes/" + id + "/mensajes");
        return ResponseEntity.created(ubicacion).body(mensaje);
    }

    // ---------- VALORACIONES ----------

    // POST /api/v1/solicitudes/5/valoraciones -> valorar a la otra persona (201)
    @Operation(summary = "Valorar a la otra persona (solo si la solicitud está FINALIZADA)")
    @PostMapping("/solicitudes/{id}/valoraciones")
    public ResponseEntity<ValoracionResponse> valorar(@PathVariable Long id,
                                                      @Valid @RequestBody ValoracionRequest datos) {
        ValoracionResponse valoracion = interaccionServicio.valorar(id, datos);
        URI ubicacion = URI.create("/api/v1/solicitudes/" + id + "/valoraciones");
        return ResponseEntity.created(ubicacion).body(valoracion);
    }

    // ---------- NOTIFICACIONES ----------

    // GET /api/v1/notificaciones?leida=false -> mis notificaciones (si no pones leida, salen todas)
    @Operation(summary = "Ver mis notificaciones (se puede filtrar por leída)")
    @GetMapping("/notificaciones")
    public Page<NotificacionResponse> listarNotificaciones(@RequestParam(required = false) Boolean leida,
                                                           @PageableDefault(size = 15) Pageable paginacion) {
        return interaccionServicio.listarNotificaciones(leida, paginacion);
    }

    // PATCH /api/v1/notificaciones/7/leida -> marcar una notificación como leída (204)
    @Operation(summary = "Marcar una notificación como leída")
    @PatchMapping("/notificaciones/{id}/leida")
    public ResponseEntity<Void> marcarLeida(@PathVariable Long id) {
        interaccionServicio.marcarNotificacionLeida(id);
        return ResponseEntity.noContent().build();
    }
}