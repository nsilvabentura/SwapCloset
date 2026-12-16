package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.request.ActualizarPerfilRequest;
import es.safareyes.swapcloset.dto.response.PrendaTarjetaProyeccion;
import es.safareyes.swapcloset.dto.response.UsuarioResponse;
import es.safareyes.swapcloset.servicio.UsuarioServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Usuarios", description = "Mi perfil, perfiles de otras personas y moderación")
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    // GET /api/v1/usuarios/me -> mi perfil
    @Operation(summary = "Ver mi perfil")
    @GetMapping("/me")
    public UsuarioResponse verMiPerfil() {
        return usuarioServicio.obtenerMiPerfil();
    }

    // PUT /api/v1/usuarios/me -> editar mi perfil, tallas y estilos
    @Operation(summary = "Editar mi perfil, tallas y estilos")
    @PutMapping("/me")
    public UsuarioResponse actualizarMiPerfil(@Valid @RequestBody ActualizarPerfilRequest datos) {
        return usuarioServicio.actualizarMiPerfil(datos);
    }

    // GET /api/v1/usuarios/me/prendas-disponibles -> mis prendas que puedo ofrecer en un intercambio
    // (para el desplegable del Angular)
    @Operation(summary = "Mis prendas disponibles para ofrecer en un intercambio")
    @GetMapping("/me/prendas-disponibles")
    public List<PrendaTarjetaProyeccion> verMisPrendasDisponibles() {
        return usuarioServicio.listarMisPrendasDisponibles();
    }

    // GET /api/v1/usuarios/afines -> personas con estilos parecidos a los míos
    @Operation(summary = "Personas con estilos parecidos a los míos")
    @GetMapping("/afines")
    public List<UsuarioResponse> buscarAfines() {
        return usuarioServicio.buscarAfines();
    }

    // GET /api/v1/usuarios/3 -> perfil público de otra persona (estilos, tallas, reputación)
    @Operation(summary = "Ver el perfil de otra persona con su reputación")
    @GetMapping("/{id}")
    public UsuarioResponse verPerfil(@PathVariable Long id) {
        return usuarioServicio.obtenerPerfil(id);
    }

    // GET /api/v1/usuarios/3/prendas -> las prendas de esa persona (su "armario")
    @Operation(summary = "Ver las prendas de una persona (su armario)")
    @GetMapping("/{id}/prendas")
    public List<PrendaTarjetaProyeccion> verArmario(@PathVariable Long id) {
        return usuarioServicio.listarArmarioUsuario(id);
    }

    // PATCH /api/v1/usuarios/3/desactivar -> bloquear a alguien (solo ADMIN o MODERADOR)
    @Operation(summary = "Desactivar a un usuario (solo ADMIN o MODERADOR)")
    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MODERADOR')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        usuarioServicio.desactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}