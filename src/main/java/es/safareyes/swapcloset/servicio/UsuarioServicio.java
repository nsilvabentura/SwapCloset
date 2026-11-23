package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.*;
import es.safareyes.swapcloset.excepcion.*;
import es.safareyes.swapcloset.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final EstiloRepositorio estiloRepositorio;
    private final ValoracionRepositorio valoracionRepositorio;
    private final PrendaRepositorio prendaRepositorio;

    public Usuario obtenerUsuarioActual() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepositorio.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(Long id) {
        Usuario u = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return mapearPerfil(u);
    }

    @Transactional
    public UsuarioResponse actualizarMiPerfil(ActualizarPerfilRequest req) {
        Usuario u = obtenerUsuarioActual();
        List<Estilo> estilos = estiloRepositorio.findAllById(req.estilosIds());
        if (estilos.isEmpty()) {
            throw new ReglaNegocioException("Debes elegir al menos un estilo");
        }

        u.setNombre(req.nombre());
        u.setApellidos(req.apellidos());
        u.setCiudad(req.ciudad());
        u.setBiografia(req.biografia());
        u.setTallaCamiseta(req.tallaCamiseta());
        u.setTallaPantalon(req.tallaPantalon());
        u.setTallaCalzado(req.tallaCalzado());
        u.setEstilos(new HashSet<>(estilos));

        return mapearPerfil(usuarioRepositorio.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> buscarAfines() {
        Usuario actual = obtenerUsuarioActual();
        return usuarioRepositorio.buscarUsuariosAfines(actual.getId())
                .stream()
                .map(this::mapearPerfil)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrendaTarjetaProyeccion> listarArmarioUsuario(Long usuarioId) {
        return prendaRepositorio.findByPropietarioIdAndEstadoPublicacionNot(usuarioId, EstadoPublicacion.RETIRADA);
    }

    @Transactional
    public void desactivarUsuario(Long id) {
        Usuario u = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        u.setActivo(false);
        usuarioRepositorio.save(u);
    }

    private UsuarioResponse mapearPerfil(Usuario u) {
        List<String> nombresEstilos = u.getEstilos().stream().map(Estilo::getNombre).toList();
        Double media = valoracionRepositorio.obtenerMedia(u.getId());
        long total = valoracionRepositorio.countByEvaluadoId(u.getId());
        return new UsuarioResponse(
                u.getId(), u.getUsername(), u.getNombre(), u.getApellidos(), u.getCiudad(),
                u.getBiografia(), u.getTallaCamiseta(), u.getTallaPantalon(), u.getTallaCalzado(),
                nombresEstilos, media, total
        );
    }
}