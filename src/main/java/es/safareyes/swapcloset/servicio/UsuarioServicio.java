package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.request.ActualizarPerfilRequest;
import es.safareyes.swapcloset.dto.response.PrendaTarjetaProyeccion;
import es.safareyes.swapcloset.dto.response.RankingUsuarioProyeccion;
import es.safareyes.swapcloset.dto.response.UsuarioResponse;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.Estilo;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.excepcion.RecursoNoEncontradoException;
import es.safareyes.swapcloset.excepcion.ReglaNegocioException;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.EstiloRepositorio;
import es.safareyes.swapcloset.repositorio.PrendaRepositorio;
import es.safareyes.swapcloset.repositorio.UsuarioRepositorio;
import es.safareyes.swapcloset.repositorio.ValoracionRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final EstiloRepositorio estiloRepositorio;
    private final ValoracionRepositorio valoracionRepositorio;
    private final PrendaRepositorio prendaRepositorio;
    private final SwapMapper mapper;

    // El usuario que ha hecho la petición (el del token)
    public Usuario obtenerUsuarioActual() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepositorio.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerMiPerfil() {
        Usuario yo = obtenerUsuarioActual();
        return aPerfil(yo);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(Long id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        return aPerfil(usuario);
    }

    @Transactional
    public UsuarioResponse actualizarMiPerfil(ActualizarPerfilRequest datos) {
        Usuario yo = obtenerUsuarioActual();

        // Copia nombre, ciudad, tallas... del DTO al usuario (lo que venga null no se toca)
        mapper.actualizarPerfil(datos, yo);
        // Los estilos llegan como ids: hay que buscarlos en la BD
        yo.setEstilos(buscarEstilos(datos.estilosIds()));

        usuarioRepositorio.save(yo);
        log.info("Perfil actualizado: {}", yo.getUsername());
        return aPerfil(yo);
    }

    // Lo usan el registro y editar perfil. Si algún id no existe, error 422
    public Set<Estilo> buscarEstilos(Set<Long> ids) {
        List<Estilo> estilos = estiloRepositorio.findAllById(ids);
        if (estilos.size() != ids.size()) {
            throw new ReglaNegocioException("Alguno de los estilos elegidos no existe");
        }
        return new HashSet<>(estilos);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> buscarAfines() {
        Usuario yo = obtenerUsuarioActual();
        List<Usuario> afines = usuarioRepositorio.buscarAfines(yo.getId());

        List<UsuarioResponse> resultado = new ArrayList<>();
        for (Usuario usuario : afines) {
            resultado.add(aPerfil(usuario));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<PrendaTarjetaProyeccion> listarArmarioUsuario(Long usuarioId) {
        return prendaRepositorio.findByPropietarioIdAndEstadoPublicacionNot(usuarioId, EstadoPublicacion.RETIRADA);
    }

    @Transactional(readOnly = true)
    public List<PrendaTarjetaProyeccion> listarMisPrendasDisponibles() {
        Usuario yo = obtenerUsuarioActual();
        return prendaRepositorio.findByPropietarioIdAndEstadoPublicacion(yo.getId(), EstadoPublicacion.DISPONIBLE);
    }

    @Transactional
    public void desactivarUsuario(Long id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        usuario.setActivo(false);
        usuarioRepositorio.save(usuario);
        log.info("Usuario desactivado: {}", usuario.getUsername());
    }

    @Transactional(readOnly = true)
    public List<RankingUsuarioProyeccion> rankingDelMes() {
        return usuarioRepositorio.rankingDelMes();
    }

    // Convierte un usuario en su perfil, con la media de valoraciones (1 decimal) y el total (RN-09)
    private UsuarioResponse aPerfil(Usuario usuario) {
        Double media = valoracionRepositorio.obtenerMedia(usuario.getId());
        Double mediaRedondeada = Math.round(media * 10) / 10.0;
        Long total = valoracionRepositorio.countByEvaluadoId(usuario.getId());
        return mapper.aUsuarioResponse(usuario, mediaRedondeada, total);
    }
}