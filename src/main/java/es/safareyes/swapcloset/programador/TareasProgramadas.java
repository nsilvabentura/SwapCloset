package es.safareyes.swapcloset.programador;

import es.safareyes.swapcloset.servicio.SolicitudServicio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Tareas que se ejecutan solas cada cierto tiempo.
// Aquí NO hay lógica: solo se llama al servicio que la tiene.
@Slf4j
@Component
@RequiredArgsConstructor
public class TareasProgramadas {

    private final SolicitudServicio solicitudServicio;

    // Cada día a las 08:00 (la hora está en application.yml -> app.cron.diario)
    @Scheduled(cron = "${app.cron.diario}")
    public void revisionDiaria() {
        log.info("Empieza la revisión diaria de solicitudes y préstamos");
        solicitudServicio.revisionDiaria();
        log.info("Termina la revisión diaria");
    }
}