package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.entidad.Notificacion;
import es.safareyes.swapcloset.entidad.TipoNotificacion;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.repositorio.NotificacionRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Un solo sitio para crear notificaciones. Lo usan las solicitudes, el chat, las valoraciones
// y la tarea programada (antes cada uno tenía su propio método repetido)
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionServicio {

    private final NotificacionRepositorio notificacionRepositorio;

    // destinatario: a quién le llega
    // tipo: NUEVA_SOLICITUD, NUEVO_MENSAJE...
    // mensaje: el texto que verá ("carlos99 te ha enviado una solicitud...")
    // recurso y recursoId: a qué se refiere (por ejemplo "SOLICITUD" y el id 5), para que el Angular pueda abrirlo
    @Transactional
    public void crear(Usuario destinatario, TipoNotificacion tipo, String mensaje, String recurso, Long recursoId) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        notificacion.setTipo(tipo);
        notificacion.setMensaje(mensaje);
        notificacion.setRecurso(recurso);
        notificacion.setRecursoId(recursoId);
        notificacionRepositorio.save(notificacion);

        log.info("Notificación {} para {}", tipo, destinatario.getUsername());
    }
}