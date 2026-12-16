package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.response.ActividadMensualProyeccion;
import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.entidad.Solicitud;
import es.safareyes.swapcloset.entidad.TipoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SolicitudRepositorio extends JpaRepository<Solicitud, Long> {

    // ---------- Q1: métodos derivados del nombre ----------

    // ¿Ya tengo una solicitud en ese estado (PENDIENTE) para esta prenda?
    boolean existsBySolicitanteIdAndPrendaSolicitadaIdAndEstado(Long solicitanteId, Long prendaId, EstadoSolicitud estado);

    // ¿Cuántos préstamos activos tengo? (estados ACEPTADA y RETRASADA)
    long countBySolicitanteIdAndTipoAndEstadoIn(Long solicitanteId, TipoSolicitud tipo, List<EstadoSolicitud> estados);

    // Las solicitudes que yo he enviado, de la más nueva a la más antigua
    List<Solicitud> findBySolicitanteIdOrderByCreadaEnDesc(Long solicitanteId);

    // Tarea programada: préstamos que vencen en esa fecha (mañana) y que aún no se han avisado
    List<Solicitud> findByTipoAndEstadoAndFechaFinAndAvisoVencimientoEnviadoFalse(TipoSolicitud tipo, EstadoSolicitud estado, LocalDate fechaFin);

    // Tarea programada: préstamos cuya fecha de fin ya ha pasado
    List<Solicitud> findByTipoAndEstadoAndFechaFinBefore(TipoSolicitud tipo, EstadoSolicitud estado, LocalDate hoy);

    // ---------- Q2: JPQL con JOIN ----------

    // Las solicitudes que me han hecho a mí (las de prendas mías)
    @Query("SELECT s FROM Solicitud s " +
            "JOIN s.prendaSolicitada p " +
            "WHERE p.propietario.id = :propietarioId " +
            "ORDER BY s.creadaEn DESC")
    List<Solicitud> buscarRecibidas(@Param("propietarioId") Long propietarioId);

    // ---------- Q4: modificaciones masivas (UPDATE de muchas filas a la vez) ----------

    // Al aceptar una solicitud: las demás pendientes de la misma prenda pasan a rechazadas
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Solicitud s SET s.estado = :rechazada " +
            "WHERE s.prendaSolicitada.id = :prendaId AND s.id <> :aceptadaId AND s.estado = :pendiente")
    int rechazarOtrasPendientes(@Param("prendaId") Long prendaId,
                                @Param("aceptadaId") Long aceptadaId,
                                @Param("pendiente") EstadoSolicitud pendiente,
                                @Param("rechazada") EstadoSolicitud rechazada);

    // Tarea programada: las pendientes creadas antes de la fecha límite (hace 7 días) pasan a caducadas
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Solicitud s SET s.estado = :caducada " +
            "WHERE s.estado = :pendiente AND s.creadaEn < :limite")
    int caducarPendientesAntiguas(@Param("limite") LocalDateTime limite,
                                  @Param("pendiente") EstadoSolicitud pendiente,
                                  @Param("caducada") EstadoSolicitud caducada);

    // Al retirar una prenda: sus solicitudes pendientes pasan a canceladas
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Solicitud s SET s.estado = :cancelada " +
            "WHERE s.prendaSolicitada.id = :prendaId AND s.estado = :pendiente")
    int cancelarPendientesDePrenda(@Param("prendaId") Long prendaId,
                                   @Param("pendiente") EstadoSolicitud pendiente,
                                   @Param("cancelada") EstadoSolicitud cancelada);

    // ---------- Q3: SQL nativo con funciones de PostgreSQL ----------

    // Informe: por cada mes y categoría, cuántos intercambios y cuántos préstamos se han pedido
    @Query(value = """
            SELECT TO_CHAR(DATE_TRUNC('month', s.creada_en), 'YYYY-MM') AS mes,
                   c.nombre AS categoria,
                   COUNT(CASE WHEN s.tipo = 'INTERCAMBIO' THEN 1 END) AS intercambios,
                   COUNT(CASE WHEN s.tipo = 'PRESTAMO' THEN 1 END) AS prestamos
            FROM solicitudes s
            JOIN prendas p ON p.id_prenda = s.id_prenda_solicitada
            JOIN categorias c ON c.id_categoria = p.id_categoria
            WHERE s.creada_en BETWEEN :desde AND :hasta
            GROUP BY mes, c.nombre
            ORDER BY mes DESC, c.nombre
            """, nativeQuery = true)
    List<ActividadMensualProyeccion> informeActividadMensual(@Param("desde") LocalDateTime desde,
                                                             @Param("hasta") LocalDateTime hasta);
}