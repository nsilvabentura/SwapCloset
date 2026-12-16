package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.response.ActividadMensualProyeccion;
import es.safareyes.swapcloset.dto.request.SolicitudRequest;
import es.safareyes.swapcloset.dto.response.SolicitudResponse;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.entidad.Modalidad;
import es.safareyes.swapcloset.entidad.Prenda;
import es.safareyes.swapcloset.entidad.Solicitud;
import es.safareyes.swapcloset.entidad.TipoNotificacion;
import es.safareyes.swapcloset.entidad.TipoSolicitud;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.excepcion.AccesoDenegadoException;
import es.safareyes.swapcloset.excepcion.ConflictoException;
import es.safareyes.swapcloset.excepcion.RecursoNoEncontradoException;
import es.safareyes.swapcloset.excepcion.ReglaNegocioException;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.PrendaRepositorio;
import es.safareyes.swapcloset.repositorio.SolicitudRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SolicitudServicio {

    private static final int MAX_DIAS_PRESTAMO = 30;
    private static final int MAX_PRESTAMOS_ACTIVOS = 3;

    private final SolicitudRepositorio solicitudRepositorio;
    private final PrendaRepositorio prendaRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final NotificacionServicio notificacionServicio;
    private final SwapMapper mapper;

    // =====================================================================
    // CREAR UNA SOLICITUD (RN-04 y RN-05)
    // =====================================================================

    @Transactional
    public SolicitudResponse crear(SolicitudRequest datos) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Prenda prenda = buscarPrenda(datos.prendaSolicitadaId());

        // RN-04: comprobaciones de la prenda que pido
        if (prenda.getPropietario().getId().equals(yo.getId())) {
            throw new ReglaNegocioException("No puedes solicitar tu propia prenda");
        }
        if (prenda.getEstadoPublicacion() != EstadoPublicacion.DISPONIBLE) {
            throw new ReglaNegocioException("La prenda no está disponible");
        }
        if (!admiteTipo(prenda.getModalidad(), datos.tipo())) {
            throw new ReglaNegocioException("Esta prenda no se ofrece para " + datos.tipo());
        }
        if (solicitudRepositorio.existsBySolicitanteIdAndPrendaSolicitadaIdAndEstado(
                yo.getId(), prenda.getId(), EstadoSolicitud.PENDIENTE)) {
            throw new ConflictoException("Ya tienes una solicitud pendiente de esta prenda");
        }

        Solicitud solicitud = new Solicitud();
        solicitud.setTipo(datos.tipo());
        solicitud.setSolicitante(yo);
        solicitud.setPrendaSolicitada(prenda);

        // RN-05: según el tipo, se comprueba una cosa u otra
        if (datos.tipo() == TipoSolicitud.INTERCAMBIO) {
            solicitud.setPrendaOfrecida(validarPrendaOfrecida(datos, yo));
        } else {
            validarPrestamo(datos, yo);
            solicitud.setFechaInicio(datos.fechaInicio());
            solicitud.setFechaFin(datos.fechaFin());
        }

        Solicitud guardada = solicitudRepositorio.save(solicitud);

        notificacionServicio.crear(prenda.getPropietario(), TipoNotificacion.NUEVA_SOLICITUD,
                yo.getUsername() + " te ha enviado una solicitud por " + prenda.getTitulo(),
                "SOLICITUD", guardada.getId());

        log.info("Solicitud {} creada por {} ({})", guardada.getId(), yo.getUsername(), datos.tipo());
        return mapper.aSolicitudResponse(guardada);
    }

    // ¿La modalidad de la prenda permite este tipo de solicitud?
    private boolean admiteTipo(Modalidad modalidad, TipoSolicitud tipo) {
        if (modalidad == Modalidad.AMBAS) {
            return true;
        }
        if (modalidad == Modalidad.INTERCAMBIO && tipo == TipoSolicitud.INTERCAMBIO) {
            return true;
        }
        if (modalidad == Modalidad.PRESTAMO && tipo == TipoSolicitud.PRESTAMO) {
            return true;
        }
        return false;
    }

    // RN-05 (intercambio): ofrezco una prenda MÍA y DISPONIBLE
    private Prenda validarPrendaOfrecida(SolicitudRequest datos, Usuario yo) {
        if (datos.prendaOfrecidaId() == null) {
            throw new ReglaNegocioException("En un intercambio tienes que ofrecer una prenda tuya");
        }
        Prenda ofrecida = buscarPrenda(datos.prendaOfrecidaId());
        if (!ofrecida.getPropietario().getId().equals(yo.getId())) {
            throw new ReglaNegocioException("La prenda que ofreces tiene que ser tuya");
        }
        if (ofrecida.getEstadoPublicacion() != EstadoPublicacion.DISPONIBLE) {
            throw new ReglaNegocioException("La prenda que ofreces tiene que estar disponible");
        }
        return ofrecida;
    }

    // RN-05 (préstamo): fechas correctas, máximo 30 días y máximo 3 préstamos activos
    private void validarPrestamo(SolicitudRequest datos, Usuario yo) {
        LocalDate inicio = datos.fechaInicio();
        LocalDate fin = datos.fechaFin();

        if (inicio == null || fin == null) {
            throw new ReglaNegocioException("Un préstamo necesita fecha de inicio y de fin");
        }
        if (inicio.isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("El préstamo no puede empezar antes de hoy");
        }
        if (!fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La fecha de fin tiene que ser posterior a la de inicio");
        }
        if (ChronoUnit.DAYS.between(inicio, fin) > MAX_DIAS_PRESTAMO) {
            throw new ReglaNegocioException("Un préstamo dura como máximo " + MAX_DIAS_PRESTAMO + " días");
        }

        long activos = solicitudRepositorio.countBySolicitanteIdAndTipoAndEstadoIn(
                yo.getId(), TipoSolicitud.PRESTAMO, List.of(EstadoSolicitud.ACEPTADA, EstadoSolicitud.RETRASADA));
        if (activos >= MAX_PRESTAMOS_ACTIVOS) {
            throw new ReglaNegocioException("Ya tienes " + MAX_PRESTAMOS_ACTIVOS + " préstamos activos");
        }
    }

    // =====================================================================
    // LISTAR MIS SOLICITUDES
    // =====================================================================

    @Transactional(readOnly = true)
    public List<SolicitudResponse> listar(String bandeja, EstadoSolicitud estado) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();

        List<Solicitud> solicitudes;
        if (bandeja.equalsIgnoreCase("enviadas")) {
            solicitudes = solicitudRepositorio.findBySolicitanteIdOrderByCreadaEnDesc(yo.getId());
        } else {
            solicitudes = solicitudRepositorio.buscarRecibidas(yo.getId());
        }

        List<SolicitudResponse> resultado = new ArrayList<>();
        for (Solicitud solicitud : solicitudes) {
            // Si me piden un estado concreto, solo meto las de ese estado
            if (estado == null || solicitud.getEstado() == estado) {
                resultado.add(mapper.aSolicitudResponse(solicitud));
            }
        }
        return resultado;
    }

    // =====================================================================
    // CAMBIAR DE ESTADO (RN-06 y RN-07)
    // =====================================================================

    @Transactional
    public SolicitudResponse cambiarEstado(Long id, EstadoSolicitud nuevoEstado) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Solicitud solicitud = buscarSolicitud(id);

        boolean soyDuena = solicitud.getPrendaSolicitada().getPropietario().getId().equals(yo.getId());
        boolean soySolicitante = solicitud.getSolicitante().getId().equals(yo.getId());
        if (!soyDuena && !soySolicitante) {
            throw new AccesoDenegadoException("No participas en esta solicitud");
        }

        switch (nuevoEstado) {
            case ACEPTADA -> aceptar(solicitud, soyDuena);
            case RECHAZADA -> rechazar(solicitud, soyDuena);
            case CANCELADA -> cancelar(solicitud, soySolicitante);
            case FINALIZADA -> finalizar(solicitud, soyDuena);
            default -> throw new ReglaNegocioException("No puedes pasar una solicitud a " + nuevoEstado);
        }

        log.info("Solicitud {} pasa a {} por {}", id, nuevoEstado, yo.getUsername());
        // La volvemos a leer de la BD para devolverla actualizada
        return mapper.aSolicitudResponse(buscarSolicitud(id));
    }

    // PENDIENTE -> ACEPTADA (solo la dueña)
    private void aceptar(Solicitud solicitud, boolean soyDuena) {
        if (!soyDuena) {
            throw new AccesoDenegadoException("Solo la dueña de la prenda puede aceptar");
        }
        comprobarEstado(solicitud, EstadoSolicitud.PENDIENTE);

        Prenda prenda = solicitud.getPrendaSolicitada();
        solicitud.setEstado(EstadoSolicitud.ACEPTADA);

        // RN-07: la prenda pasa a PRESTADA (préstamo) o RESERVADA (intercambio)
        if (solicitud.getTipo() == TipoSolicitud.PRESTAMO) {
            prenda.setEstadoPublicacion(EstadoPublicacion.PRESTADA);
        } else {
            prenda.setEstadoPublicacion(EstadoPublicacion.RESERVADA);
            solicitud.getPrendaOfrecida().setEstadoPublicacion(EstadoPublicacion.RESERVADA);
            prendaRepositorio.save(solicitud.getPrendaOfrecida());
        }
        prendaRepositorio.save(prenda);
        solicitudRepositorio.save(solicitud);

        notificacionServicio.crear(solicitud.getSolicitante(), TipoNotificacion.SOLICITUD_ACEPTADA,
                "Han aceptado tu solicitud por " + prenda.getTitulo(), "SOLICITUD", solicitud.getId());

        // RN-07: las demás solicitudes pendientes de esta prenda se rechazan solas
        solicitudRepositorio.rechazarOtrasPendientes(prenda.getId(), solicitud.getId(),
                EstadoSolicitud.PENDIENTE, EstadoSolicitud.RECHAZADA);
    }

    // PENDIENTE -> RECHAZADA (solo la dueña)
    private void rechazar(Solicitud solicitud, boolean soyDuena) {
        if (!soyDuena) {
            throw new AccesoDenegadoException("Solo la dueña de la prenda puede rechazar");
        }
        comprobarEstado(solicitud, EstadoSolicitud.PENDIENTE);

        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitudRepositorio.save(solicitud);

        notificacionServicio.crear(solicitud.getSolicitante(), TipoNotificacion.SOLICITUD_RECHAZADA,
                "Han rechazado tu solicitud por " + solicitud.getPrendaSolicitada().getTitulo(),
                "SOLICITUD", solicitud.getId());
    }

    // PENDIENTE -> CANCELADA (solo quien la envió)
    private void cancelar(Solicitud solicitud, boolean soySolicitante) {
        if (!soySolicitante) {
            throw new AccesoDenegadoException("Solo quien envió la solicitud puede cancelarla");
        }
        comprobarEstado(solicitud, EstadoSolicitud.PENDIENTE);

        solicitud.setEstado(EstadoSolicitud.CANCELADA);
        solicitudRepositorio.save(solicitud);
    }

    // ACEPTADA o RETRASADA -> FINALIZADA (solo la dueña)
    private void finalizar(Solicitud solicitud, boolean soyDuena) {
        if (!soyDuena) {
            throw new AccesoDenegadoException("Solo la dueña de la prenda puede finalizar");
        }
        if (solicitud.getEstado() != EstadoSolicitud.ACEPTADA && solicitud.getEstado() != EstadoSolicitud.RETRASADA) {
            throw new ReglaNegocioException("Solo se puede finalizar una solicitud aceptada o retrasada");
        }

        solicitud.setEstado(EstadoSolicitud.FINALIZADA);
        Prenda prenda = solicitud.getPrendaSolicitada();

        // RN-07: en un intercambio, cada prenda pasa a ser de la otra persona
        if (solicitud.getTipo() == TipoSolicitud.INTERCAMBIO) {
            Prenda ofrecida = solicitud.getPrendaOfrecida();
            Usuario duena = prenda.getPropietario();

            prenda.setPropietario(solicitud.getSolicitante());
            ofrecida.setPropietario(duena);
            ofrecida.setEstadoPublicacion(EstadoPublicacion.DISPONIBLE);
            prendaRepositorio.save(ofrecida);
        }
        // En los dos casos la prenda vuelve a estar DISPONIBLE
        prenda.setEstadoPublicacion(EstadoPublicacion.DISPONIBLE);
        prendaRepositorio.save(prenda);
        solicitudRepositorio.save(solicitud);
    }

    // RN-06: si el cambio no se puede hacer desde el estado actual -> 422
    private void comprobarEstado(Solicitud solicitud, EstadoSolicitud estadoNecesario) {
        if (solicitud.getEstado() != estadoNecesario) {
            throw new ReglaNegocioException("La solicitud está " + solicitud.getEstado()
                    + " y tiene que estar " + estadoNecesario + " para hacer este cambio");
        }
    }

    // =====================================================================
    // INFORME (endpoint 16)
    // =====================================================================

    @Transactional(readOnly = true)
    public List<ActividadMensualProyeccion> obtenerInformeMensual(LocalDate desde, LocalDate hasta) {
        // Si no mandan fechas: los últimos 6 meses hasta hoy
        if (desde == null) {
            desde = LocalDate.now().minusMonths(6);
        }
        if (hasta == null) {
            hasta = LocalDate.now();
        }
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return solicitudRepositorio.informeActividadMensual(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));
    }

    // =====================================================================
    // TAREA PROGRAMADA (la llama TareasProgramadas cada día a las 08:00)
    // =====================================================================

    @Transactional
    public void revisionDiaria() {
        LocalDate hoy = LocalDate.now();

        // 1. Solicitudes pendientes de hace más de 7 días -> CADUCADA
        int caducadas = solicitudRepositorio.caducarPendientesAntiguas(
                LocalDateTime.now().minusDays(7), EstadoSolicitud.PENDIENTE, EstadoSolicitud.CADUCADA);

        // 2. Préstamos que vencen mañana -> aviso (una sola vez gracias a avisoVencimientoEnviado)
        List<Solicitud> vencenManana = solicitudRepositorio.findByTipoAndEstadoAndFechaFinAndAvisoVencimientoEnviadoFalse(
                TipoSolicitud.PRESTAMO, EstadoSolicitud.ACEPTADA, hoy.plusDays(1));
        for (Solicitud solicitud : vencenManana) {
            solicitud.setAvisoVencimientoEnviado(true);
            solicitudRepositorio.save(solicitud);
            notificacionServicio.crear(solicitud.getSolicitante(), TipoNotificacion.PRESTAMO_VENCE_MANANA,
                    "Mañana tienes que devolver " + solicitud.getPrendaSolicitada().getTitulo(),
                    "SOLICITUD", solicitud.getId());
        }

        // 3. Préstamos que ya han vencido -> RETRASADA y aviso a las DOS personas
        List<Solicitud> vencidos = solicitudRepositorio.findByTipoAndEstadoAndFechaFinBefore(
                TipoSolicitud.PRESTAMO, EstadoSolicitud.ACEPTADA, hoy);
        for (Solicitud solicitud : vencidos) {
            solicitud.setEstado(EstadoSolicitud.RETRASADA);
            solicitud.setAvisoRetrasoEnviado(true);
            solicitudRepositorio.save(solicitud);

            String mensaje = "El préstamo de " + solicitud.getPrendaSolicitada().getTitulo() + " está retrasado";
            notificacionServicio.crear(solicitud.getSolicitante(), TipoNotificacion.PRESTAMO_RETRASADO,
                    mensaje, "SOLICITUD", solicitud.getId());
            notificacionServicio.crear(solicitud.getPrendaSolicitada().getPropietario(), TipoNotificacion.PRESTAMO_RETRASADO,
                    mensaje, "SOLICITUD", solicitud.getId());
        }

        log.info("Revisión diaria: {} caducadas, {} avisos de vencimiento, {} retrasadas",
                caducadas, vencenManana.size(), vencidos.size());
    }

    // =====================================================================
    // MÉTODOS DE AYUDA
    // =====================================================================

    private Solicitud buscarSolicitud(Long id) {
        return solicitudRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la solicitud con id " + id));
    }

    private Prenda buscarPrenda(Long id) {
        return prendaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la prenda con id " + id));
    }
}