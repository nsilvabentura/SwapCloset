package es.safareyes.swapcloset.dto.response;
public record AuthResponse(String token, Long idUsuario, String username, String rol) {}