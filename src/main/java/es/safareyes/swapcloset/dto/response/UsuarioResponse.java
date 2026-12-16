package es.safareyes.swapcloset.dto.response;
import java.util.List;

public record UsuarioResponse(
        Long id, String username, String nombre, String apellidos, String ciudad,
        String biografia, String tallaCamiseta, Integer tallaPantalon, Integer tallaCalzado,
        List<String> estilos, Double mediaValoraciones, Long totalValoraciones
) {}