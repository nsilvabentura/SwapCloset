package es.safareyes.swapcloset.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

// Datos que se mandan en PUT /api/v1/usuarios/me
public record ActualizarPerfilRequest(

        @NotBlank String nombre,
        @NotBlank String apellidos,
        @NotBlank String ciudad,
        @Size(max = 255) String biografia,

        // RN-02: tallas válidas (si no se manda la talla, se deja vacía y no pasa nada)
        @Pattern(regexp = "XS|S|M|L|XL|XXL", message = "La talla de camiseta debe ser XS, S, M, L, XL o XXL")
        String tallaCamiseta,

        @Min(value = 34, message = "La talla de pantalón va de 34 a 50")
        @Max(value = 50, message = "La talla de pantalón va de 34 a 50")
        Integer tallaPantalon,

        @Min(value = 35, message = "La talla de calzado va de 35 a 46")
        @Max(value = 46, message = "La talla de calzado va de 35 a 46")
        Integer tallaCalzado,

        // RN-02: entre 1 y 5 estilos
        @NotEmpty(message = "Elige al menos un estilo")
        @Size(max = 5, message = "Puedes elegir 5 estilos como máximo")
        Set<Long> estilosIds
) {}