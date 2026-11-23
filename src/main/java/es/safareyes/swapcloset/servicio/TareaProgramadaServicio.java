package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.entidad.*;
import es.safareyes.swapcloset.repositorio.NotificacionRepositorio;
import es.safareyes.swapcloset.repositorio.SolicitudRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TareaProgramadaServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final NotificacionRepositorio notificacionRepositorio;

    @Scheduled(cron = "${app.cron.diario:0 0 8 * * *}")
    @Transactional
    public void revisarSolicitudesYPrestamos() {
        LocalDate hoy = LocalDate.now();

        // 1. Caducar solicitudes pendientes de más de 7 días
        solicitudRepositorio.caducarPendientesAntiguas(LocalDateTime.now().minusDays(7));

        // 2. Avisar préstamos que vencen mañana
        List<Solicitud> vencenManana = solicitudRepositorio
                .findByTipoAndEstadoAndFechaFinAndAvisoVencimientoEnviadoFalse(
                        TipoSolicitud.PRESTAMO, EstadoSolicitud.ACEPTADA, hoy.plusDays(1));

        for (Solicitud s : vencenManana) {
            s.setAvisoVencimientoEnviado(true);
            solicitudRepositorio.save(s);
            notificar(s.getSolicitante(), TipoNotificacion.PRESTAMO_VENCE_MANANA,
                    "Recuerda devolver mañana: " + s.getPrendaSolicitada().getTitulo(), s.getId());
        }

        // 3. Marcar como retrasados los préstamos vencidos
        List<Solicitud> retrasados = solicitudRepositorio
                .findByTipoAndEstadoAndFechaFinBefore(TipoSolicitud.PRESTAMO, EstadoSolicitud.ACEPTADA, hoy);

        for (Solicitud s : retrasados) {
            s.setEstado(EstadoSolicitud.RETRASADA);
            if (!s.getAvisoRetrasoEnviado()) {
                s.setAvisoRetrasoEnviado(true);
                notificar(s.getSolicitante(), TipoNotificacion.PRESTAMO_RETRASADO,
                        "Tu préstamo de " + s.getPrendaSolicitada().getTitulo() + " está retrasado", s.getId());
            }
            solicitudRepositorio.save(s);
        }
    }

    private void notificar(Usuario destino, TipoNotificacion tipo, String mensaje, Long solicitudId) {
        Notificacion n = new Notificacion();
        n.setDestinatario(destino);
        n.setTipo(tipo);
        n.setMensaje(mensaje);
        n.setRecurso("SOLICITUD");
        n.setRecursoId(solicitudId);
        notificacionRepositorio.save(n);
    }
}