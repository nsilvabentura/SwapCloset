package es.safareyes.swapcloset.dto;
import java.time.LocalDateTime;
public interface ActividadMensualProyeccion {
    LocalDateTime getMes();
    String getCategoria();
    Long getTotalSolicitudes();
    Long getFinalizadas();
}