package es.safareyes.swapcloset.dto;
import es.safareyes.swapcloset.entidad.*;
import jakarta.validation.constraints.*;
public record PrendaRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank String descripcion,
        String marca,
        @NotBlank String talla,
        @NotNull EstadoUso estadoUso,
        @NotNull Modalidad modalidad,
        @NotNull Long categoriaId
) {}