package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.*;
import es.safareyes.swapcloset.excepcion.*;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SolicitudServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final PrendaRepositorio prendaRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final SwapMapper mapper;

    @Transactional
    public SolicitudResponse crear(SolicitudRequest req) {
        Usuario solicitante = usuarioServicio.obtenerUsuarioActual();
        Prenda prendaSol = prendaRepositorio.findById(req.prendaSolicitadaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Prenda solicitada no encontrada"));

        if (prendaSol.getPropietario().getId().equals(solicitante.getId())) {
            throw new ReglaNegocioException("No puedes solicitar tu propia prenda");
        }
        if (prendaSol.getEstadoPublicacion() != EstadoPublicacion.DISPONIBLE) {
            throw new ReglaNegocioException("La prenda no está disponible");
        }
        if (solicitudRepositorio.existsBySolicitanteIdAndPrendaSolicitadaIdAndEstado(
                solicitante.getId(), prendaSol.getId(), EstadoSolicitud.PENDIENTE)) {
            throw new ReglaNegocioException("Ya tienes una solicitud pendiente para esta prenda");
        }

        long activas = solicitudRepositorio.countBySolicitanteIdAndTipoAndEstadoIn(
                solicitante.getId(), req.tipo(),
                List.of(EstadoSolicitud.PENDIENTE, EstadoSolicitud.ACEPTADA, EstadoSolicitud.RETRASADA)
        );
        if (activas >= 3) {
            throw new ReglaNegocioException("No puedes tener más de 3 solicitudes activas de este tipo");
        }

        Solicitud s = new Solicitud();
        s.setTipo(req.tipo());
        s.setSolicitante(solicitante);
        s.setPrendaSolicitada(prendaSol);

        if (req.tipo() == TipoSolicitud.INTERCAMBIO) {
            if (prendaSol.getModalidad() == Modalidad.PRESTAMO) {
                throw new ReglaNegocioException("Esta prenda solo está disponible para préstamo");
            }
            if (req.prendaOfrecidaId() == null) {
                throw new ReglaNegocioException("Debes seleccionar una prenda tuya a cambio");
            }
            Prenda prendaOfr = prendaRepositorio.findById(req.prendaOfrecidaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Prenda ofrecida no encontrada"));

            if (!prendaOfr.getPropietario().getId().equals(solicitante.getId())
                    || prendaOfr.getEstadoPublicacion() != EstadoPublicacion.DISPONIBLE) {
                throw new ReglaNegocioException("La prenda ofrecida debe ser tuya y estar disponible");
            }
            s.setPrendaOfrecida(prendaOfr);
        } else {
            if (prendaSol.getModalidad() == Modalidad.INTERCAMBIO) {
                throw new ReglaNegocioException("Esta prenda solo está disponible para intercambio");
            }
            if (req.fechaInicio() == null || req.fechaFin() == null
                    || req.fechaInicio().isBefore(LocalDate.now())
                    || !req.fechaFin().isAfter(req.fechaInicio())) {
                throw new ReglaNegocioException("Las fechas del préstamo no son válidas");
            }
            s.setFechaInicio(req.fechaInicio());
            s.setFechaFin(req.fechaFin());
        }

        Solicitud guardada = solicitudRepositorio.save(s);
        notificar(prendaSol.getPropietario(), TipoNotificacion.NUEVA_SOLICITUD,
                solicitante.getUsername() + " te ha enviado una solicitud por " + prendaSol.getTitulo(),
                guardada.getId());

        return mapper.aSolicitudResponse(guardada);
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarEnviadas() {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        return solicitudRepositorio.findBySolicitanteIdOrderByCreadaEnDesc(actual.getId())
                .stream().map(mapper::aSolicitudResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarRecibidas() {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        return solicitudRepositorio.buscarRecibidas(actual.getId())
                .stream().map(mapper::aSolicitudResponse).toList();
    }

    @Transactional
    public SolicitudResponse cambiarEstado(Long id, EstadoSolicitud estado) {
        if (estado == null) {
            throw new ReglaNegocioException("El nuevo estado es obligatorio");
        }
        return switch (estado) {
            case ACEPTADA -> aceptar(id);
            case RECHAZADA -> rechazar(id);
            case CANCELADA -> cancelar(id);
            case FINALIZADA -> finalizar(id);
            default -> throw new ReglaNegocioException("Estado no válido para este cambio: " + estado);
        };
    }

    public SolicitudResponse aceptar(Long id) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerSolicitud(id);

        if (!s.getPrendaSolicitada().getPropietario().getId().equals(actual.getId())) {
            throw new AccesoDenegadoException("Solo el dueño de la prenda puede aceptar la solicitud");
        }
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden aceptar solicitudes pendientes");
        }

        s.setEstado(EstadoSolicitud.ACEPTADA);
        Prenda prendaSol = s.getPrendaSolicitada();
        prendaSol.setEstadoPublicacion(
                s.getTipo() == TipoSolicitud.PRESTAMO ? EstadoPublicacion.PRESTADA : EstadoPublicacion.RESERVADA
        );
        prendaRepositorio.save(prendaSol);

        if (s.getPrendaOfrecida() != null) {
            s.getPrendaOfrecida().setEstadoPublicacion(EstadoPublicacion.RESERVADA);
            prendaRepositorio.save(s.getPrendaOfrecida());
        }

        solicitudRepositorio.rechazarOtrasPendientes(prendaSol.getId(), s.getId());
        notificar(s.getSolicitante(), TipoNotificacion.SOLICITUD_ACEPTADA,
                "¡Han aceptado tu solicitud por " + prendaSol.getTitulo() + "!", s.getId());

        return mapper.aSolicitudResponse(solicitudRepositorio.save(s));
    }

    public SolicitudResponse rechazar(Long id) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerSolicitud(id);

        if (!s.getPrendaSolicitada().getPropietario().getId().equals(actual.getId())) {
            throw new AccesoDenegadoException("Solo el dueño de la prenda puede rechazar la solicitud");
        }
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ReglaNegocioException("La solicitud ya no está pendiente");
        }

        s.setEstado(EstadoSolicitud.RECHAZADA);
        notificar(s.getSolicitante(), TipoNotificacion.SOLICITUD_RECHAZADA,
                "Tu solicitud por " + s.getPrendaSolicitada().getTitulo() + " fue rechazada", s.getId());

        return mapper.aSolicitudResponse(solicitudRepositorio.save(s));
    }

    public SolicitudResponse cancelar(Long id) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerSolicitud(id);

        if (!s.getSolicitante().getId().equals(actual.getId())) {
            throw new AccesoDenegadoException("Solo quien envió la solicitud puede cancelarla");
        }
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ReglaNegocioException("Solo puedes cancelar solicitudes pendientes");
        }

        s.setEstado(EstadoSolicitud.CANCELADA);
        return mapper.aSolicitudResponse(solicitudRepositorio.save(s));
    }

    public SolicitudResponse finalizar(Long id) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Solicitud s = obtenerSolicitud(id);

        boolean esParticipante = s.getSolicitante().getId().equals(actual.getId())
                || s.getPrendaSolicitada().getPropietario().getId().equals(actual.getId());
        if (!esParticipante) {
            throw new AccesoDenegadoException("No participas en esta solicitud");
        }
        if (s.getEstado() != EstadoSolicitud.ACEPTADA && s.getEstado() != EstadoSolicitud.RETRASADA) {
            throw new ReglaNegocioException("Solo se pueden finalizar solicitudes aceptadas o retrasadas");
        }

        s.setEstado(EstadoSolicitud.FINALIZADA);
        Prenda prendaSol = s.getPrendaSolicitada();

        if (s.getTipo() == TipoSolicitud.PRESTAMO) {
            prendaSol.setEstadoPublicacion(EstadoPublicacion.DISPONIBLE);
        } else {
            prendaSol.setEstadoPublicacion(EstadoPublicacion.RETIRADA);
            if (s.getPrendaOfrecida() != null) {
                s.getPrendaOfrecida().setEstadoPublicacion(EstadoPublicacion.RETIRADA);
                prendaRepositorio.save(s.getPrendaOfrecida());
            }
        }
        prendaRepositorio.save(prendaSol);

        return mapper.aSolicitudResponse(solicitudRepositorio.save(s));
    }

    @Transactional(readOnly = true)
    public List<ActividadMensualProyeccion> obtenerInformeMensual(LocalDate desde, LocalDate hasta) {
        LocalDateTime inicio = (desde != null)
                ? desde.atStartOfDay()
                : LocalDateTime.now().minusMonths(6);
        LocalDateTime fin = (hasta != null)
                ? hasta.atTime(LocalTime.MAX)
                : LocalDateTime.now();

        if (inicio.isAfter(fin)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return solicitudRepositorio.informeActividadMensual(inicio, fin);
    }

    private Solicitud obtenerSolicitud(Long id) {
        return solicitudRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada"));
    }

    private void notificar(Usuario destino, TipoNotificacion tipo, String texto, Long solicitudId) {
        Notificacion n = new Notificacion();
        n.setDestinatario(destino);
        n.setTipo(tipo);
        n.setMensaje(texto);
        n.setRecurso("SOLICITUD");
        n.setRecursoId(solicitudId);
        notificacionRepositorio.save(n);
    }
}