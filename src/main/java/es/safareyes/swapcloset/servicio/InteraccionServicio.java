package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.request.MensajeRequest;
import es.safareyes.swapcloset.dto.response.MensajeResponse;
import es.safareyes.swapcloset.dto.response.NotificacionResponse;
import es.safareyes.swapcloset.dto.request.ValoracionRequest;
import es.safareyes.swapcloset.dto.response.ValoracionResponse;
import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.entidad.Mensaje;
import es.safareyes.swapcloset.entidad.Notificacion;
import es.safareyes.swapcloset.entidad.Solicitud;
import es.safareyes.swapcloset.entidad.TipoNotificacion;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.entidad.Valoracion;
import es.safareyes.swapcloset.excepcion.AccesoDenegadoException;
import es.safareyes.swapcloset.excepcion.ConflictoException;
import es.safareyes.swapcloset.excepcion.RecursoNoEncontradoException;
import es.safareyes.swapcloset.excepcion.ReglaNegocioException;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.MensajeRepositorio;
import es.safareyes.swapcloset.repositorio.NotificacionRepositorio;
import es.safareyes.swapcloset.repositorio.SolicitudRepositorio;
import es.safareyes.swapcloset.repositorio.ValoracionRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InteraccionServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final MensajeRepositorio mensajeRepositorio;
    private final ValoracionRepositorio valoracionRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final NotificacionServicio notificacionServicio;
    private final SwapMapper mapper;

    // =====================================================================
    // CHAT (RN-08)
    // =====================================================================

    @Transactional(readOnly = true)
    public Page<MensajeResponse> listarMensajes(Long solicitudId, Pageable paginacion) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Solicitud solicitud = obtenerSolicitudDondeParticipo(solicitudId, yo);

        Page<Mensaje> mensajes = mensajeRepositorio.findBySolicitudIdOrderByEnviadoEnAsc(solicitud.getId(), paginacion);
        return mensajes.map(mapper::aMensajeResponse);
    }

    @Transactional
    public MensajeResponse enviarMensaje(Long solicitudId, MensajeRequest datos) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Solicitud solicitud = obtenerSolicitudDondeParticipo(solicitudId, yo);

        // RN-08: en solicitudes rechazadas, canceladas o caducadas ya no se puede escribir
        EstadoSolicitud estado = solicitud.getEstado();
        if (estado == EstadoSolicitud.RECHAZADA || estado == EstadoSolicitud.CANCELADA
                || estado == EstadoSolicitud.CADUCADA) {
            throw new ReglaNegocioException("No se puede escribir en una solicitud " + estado);
        }

        Mensaje mensaje = new Mensaje();
        mensaje.setContenido(datos.contenido());
        mensaje.setSolicitud(solicitud);
        mensaje.setAutor(yo);
        Mensaje guardado = mensajeRepositorio.save(mensaje);

        notificacionServicio.crear(otraPersona(solicitud, yo), TipoNotificacion.NUEVO_MENSAJE,
                yo.getUsername() + " te ha escrito en la solicitud #" + solicitud.getId(),
                "SOLICITUD", solicitud.getId());

        return mapper.aMensajeResponse(guardado);
    }

    // =====================================================================
    // VALORACIONES (RN-09)
    // =====================================================================

    @Transactional
    public ValoracionResponse valorar(Long solicitudId, ValoracionRequest datos) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Solicitud solicitud = obtenerSolicitudDondeParticipo(solicitudId, yo);

        // RN-09: solo cuando ha terminado
        if (solicitud.getEstado() != EstadoSolicitud.FINALIZADA) {
            throw new ReglaNegocioException("Solo puedes valorar cuando la solicitud está finalizada");
        }
        // RN-09: una valoración por persona y solicitud
        if (valoracionRepositorio.existsBySolicitudIdAndEvaluadorId(solicitudId, yo.getId())) {
            throw new ConflictoException("Ya has valorado esta solicitud");
        }

        Usuario valorado = otraPersona(solicitud, yo);

        Valoracion valoracion = new Valoracion();
        valoracion.setPuntuacion(datos.puntuacion());
        valoracion.setComentario(datos.comentario());
        valoracion.setSolicitud(solicitud);
        valoracion.setEvaluador(yo);
        valoracion.setEvaluado(valorado);
        Valoracion guardada = valoracionRepositorio.save(valoracion);

        notificacionServicio.crear(valorado, TipoNotificacion.NUEVA_VALORACION,
                yo.getUsername() + " te ha valorado con " + datos.puntuacion() + " estrellas",
                "VALORACION", guardada.getId());

        log.info("{} ha valorado a {} con {} estrellas", yo.getUsername(), valorado.getUsername(), datos.puntuacion());
        return mapper.aValoracionResponse(guardada);
    }

    // =====================================================================
    // NOTIFICACIONES (cada persona solo ve las suyas)
    // =====================================================================

    @Transactional(readOnly = true)
    public Page<NotificacionResponse> listarNotificaciones(Boolean leida, Pageable paginacion) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();

        Page<Notificacion> notificaciones;
        if (leida == null) {
            notificaciones = notificacionRepositorio.findByDestinatarioIdOrderByCreadaEnDesc(yo.getId(), paginacion);
        } else {
            notificaciones = notificacionRepositorio.findByDestinatarioIdAndLeidaOrderByCreadaEnDesc(yo.getId(), leida, paginacion);
        }
        return notificaciones.map(mapper::aNotificacionResponse);
    }

    @Transactional
    public void marcarNotificacionLeida(Long id) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Notificacion notificacion = notificacionRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la notificación con id " + id));

        // Regla de propiedad: solo puedo marcar las mías
        if (!notificacion.getDestinatario().getId().equals(yo.getId())) {
            throw new AccesoDenegadoException("Esta notificación no es tuya");
        }
        notificacion.setLeida(true);
        notificacionRepositorio.save(notificacion);
    }

    // =====================================================================
    // MÉTODOS DE AYUDA
    // =====================================================================

    // RN-08: solo las dos personas de la solicitud pueden ver el chat, escribir y valorar (si no, 403)
    private Solicitud obtenerSolicitudDondeParticipo(Long solicitudId, Usuario yo) {
        Solicitud solicitud = solicitudRepositorio.findById(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la solicitud con id " + solicitudId));

        boolean soySolicitante = solicitud.getSolicitante().getId().equals(yo.getId());
        boolean soyDuena = solicitud.getPrendaSolicitada().getPropietario().getId().equals(yo.getId());
        if (!soySolicitante && !soyDuena) {
            throw new AccesoDenegadoException("No participas en esta solicitud");
        }
        return solicitud;
    }

    // Si yo soy quien pidió, la otra persona es la dueña de la prenda; y al revés
    private Usuario otraPersona(Solicitud solicitud, Usuario yo) {
        if (solicitud.getSolicitante().getId().equals(yo.getId())) {
            return solicitud.getPrendaSolicitada().getPropietario();
        }
        return solicitud.getSolicitante();
    }
}