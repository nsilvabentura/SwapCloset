package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.ActividadMensualProyeccion;
import es.safareyes.swapcloset.servicio.SolicitudServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminControlador {

    private final SolicitudServicio solicitudServicio;

    @GetMapping("/informes/actividad-mensual")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ActividadMensualProyeccion> actividadMensual(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return solicitudServicio.obtenerInformeMensual(desde, hasta);
    }
}