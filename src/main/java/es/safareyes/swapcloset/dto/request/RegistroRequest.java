package es.safareyes.swapcloset.dto.request;

import es.safareyes.swapcloset.validacion.EdadMinima;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

// Datos que se mandan en POST /api/v1/auth/registro
public record RegistroRequest(

        @NotBlank
        @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
        String username,

        @NotBlank
        @Email(message = "El email no tiene un formato válido")
        String email,

        @NotBlank
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        @NotBlank String nombre,
        @NotBlank String apellidos,
        @NotBlank String ciudad,

        // RN-01: nadie menor de 16 años (validador hecho por nosotros)
        @NotNull
        @EdadMinima(16)
        LocalDate fechaNacimiento,

        @Size(max = 255) String biografia,

        // RN-02: tallas válidas (opcionales)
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