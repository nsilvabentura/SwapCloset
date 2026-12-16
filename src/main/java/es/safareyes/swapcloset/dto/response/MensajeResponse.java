package es.safareyes.swapcloset.dto.response;
import java.time.LocalDateTime;
public record MensajeResponse(Long id, String contenido, Long autorId, String autorUsername, LocalDateTime enviadoEn) {}