package es.safareyes.swapcloset.dto;
import es.safareyes.swapcloset.entidad.*;
public interface PrendaTarjetaProyeccion {
    Long getId();
    String getTitulo();
    String getTalla();
    EstadoUso getEstadoUso();
    Modalidad getModalidad();
}