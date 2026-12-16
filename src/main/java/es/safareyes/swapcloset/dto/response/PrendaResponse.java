package es.safareyes.swapcloset.dto.response;

import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.EstadoUso;
import es.safareyes.swapcloset.entidad.Modalidad;

import java.time.LocalDateTime;
import java.util.List;

public record PrendaResponse(
        Long id, String titulo, String descripcion, String marca, String talla,
        EstadoUso estadoUso, Modalidad modalidad, EstadoPublicacion estadoPublicacion,
        Long propietarioId, String propietarioUsername, String ciudad,
        Long categoriaId, String categoriaNombre, List<FotoResponse> fotos, LocalDateTime creadoEn
) {}