package es.safareyes.swapcloset.dto.response;

// Q5 (proyección por interfaz): cada fila del informe de actividad
// Los nombres de los métodos coinciden con los "AS" de la consulta nativa (mes, categoria, intercambios, prestamos)
public interface ActividadMensualProyeccion {
    String getMes();          // "2026-10"
    String getCategoria();    // "Calzado"
    Long getIntercambios();   // cuántos intercambios se pidieron ese mes en esa categoría
    Long getPrestamos();      // cuántos préstamos
}