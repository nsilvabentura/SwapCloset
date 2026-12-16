package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.response.ActividadMensualProyeccion;
import es.safareyes.swapcloset.dto.response.RankingUsuarioProyeccion;
import es.safareyes.swapcloset.servicio.SolicitudServicio;
import es.safareyes.swapcloset.servicio.UsuarioServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Informes", description = "Estadísticas solo para ADMIN y MODERADOR")
@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
public class InformeControlador {

    private final SolicitudServicio solicitudServicio;
    private final UsuarioServicio usuarioServicio;

    // GET /api/v1/informes/actividad?desde=2026-01-01&hasta=2026-12-31
    @Operation(summary = "Intercambios y préstamos por mes y categoría")
    @GetMapping("/actividad")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MODERADOR')")
    public List<ActividadMensualProyeccion> verActividad(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        return solicitudServicio.obtenerInformeMensual(desde, hasta);
    }

    // GET /api/v1/informes/ranking -> las 5 personas que más prendas han publicado este mes
    @Operation(summary = "Las 5 personas que más prendas han publicado este mes")
    @GetMapping("/ranking")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MODERADOR')")
    public List<RankingUsuarioProyeccion> verRanking() {
        return usuarioServicio.rankingDelMes();
    }
}