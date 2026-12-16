package es.safareyes.swapcloset.dto.request;

import es.safareyes.swapcloset.entidad.EstadoUso;
import es.safareyes.swapcloset.entidad.Modalidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrendaRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank String descripcion,
        String marca,
        @NotBlank String talla,
        @NotNull EstadoUso estadoUso,
        @NotNull Modalidad modalidad,
        @NotNull Long categoriaId
) {}