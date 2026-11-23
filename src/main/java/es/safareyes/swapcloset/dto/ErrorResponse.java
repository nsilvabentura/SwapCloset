package es.safareyes.swapcloset.dto;
import java.time.LocalDateTime;
public record ErrorResponse(int estado, String mensaje, LocalDateTime fecha) {}