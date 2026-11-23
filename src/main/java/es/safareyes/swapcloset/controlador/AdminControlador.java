package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.ActividadMensualProyeccion;
import es.safareyes.swapcloset.servicio.SolicitudServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminControlador {

    private final SolicitudServicio solicitudServicio;

    @GetMapping("/informes/actividad-mensual")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ActividadMensualProyeccion> actividadMensual() {
        return solicitudServicio.obtenerInformeMensual();
    }
}