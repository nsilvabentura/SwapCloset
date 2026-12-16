package es.safareyes.swapcloset.dto.response;

// Q5 (proyección por interfaz): cada fila del ranking de usuarios más activos del mes
// Los nombres coinciden con los "AS" de la consulta nativa (username, publicaciones)
public interface RankingUsuarioProyeccion {
    String getUsername();      // "carlos99"
    Long getPublicaciones();   // cuántas prendas ha publicado este mes
}