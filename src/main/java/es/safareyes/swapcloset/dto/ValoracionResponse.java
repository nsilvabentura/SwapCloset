package es.safareyes.swapcloset.dto;
import java.time.LocalDateTime;
public record ValoracionResponse(Long id, Integer puntuacion, String comentario, String evaluadorUsername, LocalDateTime creadaEn) {}