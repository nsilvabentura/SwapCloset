package es.safareyes.swapcloset.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Set;
import es.safareyes.swapcloset.validacion.EdadMinima;

public record RegistroRequest(
        @NotBlank
        @Size(min = 3, max = 50)
        String username,
        @NotBlank
        @Email
        String email,
        @NotBlank
        @Size(min = 6)
        String password,
        @NotBlank
        String nombre,
        @NotBlank
        String apellidos,
        @NotBlank
        String ciudad,
        @NotNull
        @Past
        @EdadMinima(value = 16)
        LocalDate fechaNacimiento,
        String biografia,
        String tallaCamiseta,
        Integer tallaPantalon,
        Integer tallaCalzado,
        @NotEmpty
        @Size(min = 1, max = 5)
        Set<Long> estilosIds
) {}