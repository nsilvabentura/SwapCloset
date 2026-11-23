package es.safareyes.swapcloset.dto;
import jakarta.validation.constraints.*;
public record MensajeRequest(@NotBlank @Size(max = 1000) String contenido) {}