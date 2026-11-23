package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.*;
import es.safareyes.swapcloset.excepcion.*;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InteraccionServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final MensajeRepositorio mensajeRepositorio;
    private final ValoracionRepositorio valoracionRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final SwapMapper mapper;

    @Transactional(readOnly = true)
    public Page<MensajeResponse> listarMensajes(Long solicitudId, Pageable pageable) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerYValidarParticipante(solicitudId, actual);
        return mensajeRepositorio.findBySolicitudIdOrderByEnviadoEnAsc(s.getId(), pageable)
                .map(mapper::aMensajeResponse);
    }

    @Transactional
    public MensajeResponse enviarMensaje(Long solicitudId, MensajeRequest req) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerYValidarParticipante(solicitudId, actual);

        Mensaje m = new Mensaje();
        m.setContenido(req.contenido());
        m.setSolicitud(s);
        m.setAutor(actual);
        Mensaje guardado = mensajeRepositorio.save(m);

        Usuario otro = s.getSolicitante().getId().equals(actual.getId())
                ? s.getPrendaSolicitada().getPropietario()
                : s.getSolicitante();

        crearNotificacion(otro, TipoNotificacion.NUEVO_MENSAJE,
                actual.getUsername() + " te ha escrito en la solicitud #" + s.getId(),
                "SOLICITUD", s.getId());

        return mapper.aMensajeResponse(guardado);
    }

    @Transactional
    public ValoracionResponse valorar(Long solicitudId, ValoracionRequest req) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerYValidarParticipante(solicitudId, actual);

        if (s.getEstado() != EstadoSolicitud.FINALIZADA) {
            throw new ReglaNegocioException("Solo puedes valorar cuando la solicitud esté finalizada");
        }
        if (valoracionRepositorio.existsBySolicitudIdAndEvaluadorId(solicitudId, actual.getId())) {
            throw new ReglaNegocioException("Ya has valorado esta solicitud");
        }

        Usuario evaluado = s.getSolicitante().getId().equals(actual.getId())
                ? s.getPrendaSolicitada().getPropietario()
                : s.getSolicitante();

        Valoracion v = new Valoracion();
        v.setPuntuacion(req.puntuacion());
        v.setComentario(req.comentario());
        v.setSolicitud(s);
        v.setEvaluador(actual);
        v.setEvaluado(evaluado);
        Valoracion guardada = valoracionRepositorio.save(v);

        crearNotificacion(evaluado, TipoNotificacion.NUEVA_VALORACION,
                actual.getUsername() + " te ha valorado con " + req.puntuacion() + " estrellas",
                "VALORACION", guardada.getId());

        return mapper.aValoracionResponse(guardada);
    }

    @Transactional(readOnly = true)
    public Page<NotificacionResponse> listarNotificaciones(Boolean leida, Pageable pageable) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Page<Notificacion> pagina = (leida == null)
                ? notificacionRepositorio.findByDestinatarioIdOrderByCreadaEnDesc(actual.getId(), pageable)
                : notificacionRepositorio.findByDestinatarioIdAndLeidaOrderByCreadaEnDesc(actual.getId(), leida, pageable);

        return pagina.map(mapper::aNotificacionResponse);
    }

    @Transactional
    public void marcarNotificacionLeida(Long id) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Notificacion n = notificacionRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Notificación no encontrada"));

        if (!n.getDestinatario().getId().equals(actual.getId())) {
            throw new AccesoDenegadoException("No puedes modificar esta notificación");
        }
        n.setLeida(true);
        notificacionRepositorio.save(n);
    }

    private Solicitud obtenerYValidarParticipante(Long solicitudId, Usuario actual) {
        Solicitud s = solicitudRepositorio.findById(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada"));

        boolean participa = s.getSolicitante().getId().equals(actual.getId())
                || s.getPrendaSolicitada().getPropietario().getId().equals(actual.getId());
        if (!participa) {
            throw new AccesoDenegadoException("No tienes acceso a esta solicitud");
        }
        return s;
    }

    private void crearNotificacion(Usuario destino, TipoNotificacion tipo, String msg, String recurso, Long recursoId) {
        Notificacion n = new Notificacion();
        n.setDestinatario(destino);
        n.setTipo(tipo);
        n.setMensaje(msg);
        n.setRecurso(recurso);
        n.setRecursoId(recursoId);
        notificacionRepositorio.save(n);
    }
}