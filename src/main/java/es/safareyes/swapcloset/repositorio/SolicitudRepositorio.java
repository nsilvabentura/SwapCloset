package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.ActividadMensualProyeccion;
import es.safareyes.swapcloset.entidad.*;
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

    boolean existsBySolicitanteIdAndPrendaSolicitadaIdAndEstado(Long solicitanteId, Long prendaId, EstadoSolicitud estado);
    long countBySolicitanteIdAndTipoAndEstadoIn(Long solicitanteId, TipoSolicitud tipo, List<EstadoSolicitud> estados);
    List<Solicitud> findBySolicitanteIdOrderByCreadaEnDesc(Long solicitanteId);

    @Query("SELECT s FROM Solicitud s WHERE s.prendaSolicitada.propietario.id = :propietarioId ORDER BY s.creadaEn DESC")
    List<Solicitud> buscarRecibidas(@Param("propietarioId") Long propietarioId);

    List<Solicitud> findByTipoAndEstadoAndFechaFinAndAvisoVencimientoEnviadoFalse(TipoSolicitud tipo, EstadoSolicitud estado, LocalDate fechaFin);
    List<Solicitud> findByTipoAndEstadoAndFechaFinBefore(TipoSolicitud tipo, EstadoSolicitud estado, LocalDate hoy);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Solicitud s SET s.estado = es.safareyes.swapcloset.entidad.EstadoSolicitud.RECHAZADA WHERE s.prendaSolicitada.id = :prendaId AND s.id <> :aceptadaId AND s.estado = es.safareyes.swapcloset.entidad.EstadoSolicitud.PENDIENTE")
    int rechazarOtrasPendientes(@Param("prendaId") Long prendaId, @Param("aceptadaId") Long aceptadaId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Solicitud s SET s.estado = es.safareyes.swapcloset.entidad.EstadoSolicitud.CADUCADA WHERE s.estado = es.safareyes.swapcloset.entidad.EstadoSolicitud.PENDIENTE AND s.creadaEn < :limite")
    int caducarPendientesAntiguas(@Param("limite") LocalDateTime limite);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Solicitud s SET s.estado = es.safareyes.swapcloset.entidad.EstadoSolicitud.CANCELADA WHERE s.prendaSolicitada.id = :prendaId AND s.estado = es.safareyes.swapcloset.entidad.EstadoSolicitud.PENDIENTE")
    int cancelarPendientesDePrenda(@Param("prendaId") Long prendaId);

    @Query(value = """
        SELECT DATE_TRUNC('month', s.creada_en) AS mes,
               c.nombre AS categoria,
               COUNT(s.id_solicitud) AS totalSolicitudes,
               COUNT(CASE WHEN s.estado = 'FINALIZADA' THEN 1 END) AS finalizadas
        FROM solicitudes s
        JOIN prendas p ON s.id_prenda_solicitada = p.id_prenda
        JOIN categorias c ON p.id_categoria = c.id_categoria
        WHERE s.creada_en BETWEEN :desde AND :hasta
        GROUP BY mes, c.nombre
        ORDER BY mes DESC, c.nombre ASC
        """, nativeQuery = true)
    List<ActividadMensualProyeccion> informeActividadMensual(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}