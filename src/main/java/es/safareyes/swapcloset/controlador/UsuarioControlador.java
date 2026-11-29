package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    @GetMapping("/me")
    public UsuarioResponse miPerfil() {
        return usuarioServicio.obtenerPerfil(usuarioServicio.obtenerUsuarioActual().getId());
    }

    @PutMapping("/me")
    public UsuarioResponse actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest req) {
        return usuarioServicio.actualizarMiPerfil(req);
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtenerPerfilPublico(@PathVariable Long id) {
        return usuarioServicio.obtenerPerfil(id);
    }

    @GetMapping("/{id}/prendas")
    public List<PrendaTarjetaProyeccion> listarArmario(@PathVariable Long id) {
        return usuarioServicio.listarArmarioUsuario(id);
    }

    @GetMapping("/afines")
    public List<UsuarioResponse> buscarAfines() {
        return usuarioServicio.buscarAfines();
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERADOR')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        usuarioServicio.desactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}