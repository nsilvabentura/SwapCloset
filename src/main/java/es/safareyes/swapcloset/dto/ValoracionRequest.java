package es.safareyes.swapcloset.dto;
import jakarta.validation.constraints.*;
public record ValoracionRequest(@NotNull @Min(1) @Max(5) Integer puntuacion, @Size(max = 500) String comentario) {}