package es.safareyes.swapcloset.dto;
public record AuthResponse(String token, Long idUsuario, String username, String rol) {}