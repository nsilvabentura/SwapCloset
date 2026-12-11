package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.ActualizarPerfilRequest;
import es.safareyes.swapcloset.dto.PrendaTarjetaProyeccion;
import es.safareyes.swapcloset.dto.UsuarioResponse;
import es.safareyes.swapcloset.servicio.UsuarioServicio;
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

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    // GET /api/v1/usuarios/me -> mi perfil
    @GetMapping("/me")
    public UsuarioResponse verMiPerfil() {
        return usuarioServicio.obtenerMiPerfil();
    }

    // PUT /api/v1/usuarios/me -> editar mi perfil, tallas y estilos
    @PutMapping("/me")
    public UsuarioResponse actualizarMiPerfil(@Valid @RequestBody ActualizarPerfilRequest datos) {
        return usuarioServicio.actualizarMiPerfil(datos);
    }

    // GET /api/v1/usuarios/me/prendas-disponibles -> mis prendas que puedo ofrecer en un intercambio
    // (para el desplegable del Angular)
    @GetMapping("/me/prendas-disponibles")
    public List<PrendaTarjetaProyeccion> verMisPrendasDisponibles() {
        return usuarioServicio.listarMisPrendasDisponibles();
    }

    // GET /api/v1/usuarios/afines -> personas con estilos parecidos a los míos
    @GetMapping("/afines")
    public List<UsuarioResponse> buscarAfines() {
        return usuarioServicio.buscarAfines();
    }

    // GET /api/v1/usuarios/3 -> perfil público de otra persona (estilos, tallas, reputación)
    @GetMapping("/{id}")
    public UsuarioResponse verPerfil(@PathVariable Long id) {
        return usuarioServicio.obtenerPerfil(id);
    }

    // GET /api/v1/usuarios/3/prendas -> las prendas de esa persona (su "armario")
    @GetMapping("/{id}/prendas")
    public List<PrendaTarjetaProyeccion> verArmario(@PathVariable Long id) {
        return usuarioServicio.listarArmarioUsuario(id);
    }

    // PATCH /api/v1/usuarios/3/desactivar -> bloquear a alguien (solo ADMIN o MODERADOR)
    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MODERADOR')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        usuarioServicio.desactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}