package es.safareyes.swapcloset.dto.request;
import es.safareyes.swapcloset.entidad.TipoSolicitud;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record SolicitudRequest(
        @NotNull TipoSolicitud tipo,
        @NotNull Long prendaSolicitadaId,
        Long prendaOfrecidaId,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {}