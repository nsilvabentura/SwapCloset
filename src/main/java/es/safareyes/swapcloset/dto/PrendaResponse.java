package es.safareyes.swapcloset.dto;
import es.safareyes.swapcloset.entidad.*;
import java.time.LocalDateTime;
import java.util.List;
public record PrendaResponse(
        Long id, String titulo, String descripcion, String marca, String talla,
        EstadoUso estadoUso, Modalidad modalidad, EstadoPublicacion estadoPublicacion,
        Long propietarioId, String propietarioUsername, String ciudad,
        Long categoriaId, String categoriaNombre, List<FotoResponse> fotos, LocalDateTime creadoEn
) {}