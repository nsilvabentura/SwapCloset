package es.safareyes.swapcloset.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PrendaDTO(
        Long idPrenda,
        @NotBlank(message = "El título es obligatorio") String titulo,
        String descripcion,
        String marca,
        String talla,
        String estadoUso,
        String modalidad,
        String estadoPublicacion,
        @NotNull(message = "El ID del perfil es obligatorio") Long idPerfil,
        @NotNull(message = "El ID de la categoría es obligatorio") Integer idCategoria
) {}