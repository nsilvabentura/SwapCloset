package es.safareyes.swapcloset.dto.response;

import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.entidad.TipoSolicitud;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SolicitudResponse(
        Long id, TipoSolicitud tipo, EstadoSolicitud estado,
        Long solicitanteId, String solicitanteUsername,
        Long prendaSolicitadaId, String prendaSolicitadaTitulo,
        Long prendaOfrecidaId, String prendaOfrecidaTitulo,
        LocalDate fechaInicio, LocalDate fechaFin, LocalDateTime creadaEn
) {}