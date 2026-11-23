package es.safareyes.swapcloset.dto;
import jakarta.validation.constraints.*;
import java.util.Set;
public record ActualizarPerfilRequest(
        @NotBlank String nombre,
        @NotBlank String apellidos,
        @NotBlank String ciudad,
        String biografia,
        String tallaCamiseta,
        Integer tallaPantalon,
        Integer tallaCalzado,
        @NotEmpty @Size(min = 1, max = 5) Set<Long> estilosIds
) {}