package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ValoracionRepositorio extends JpaRepository<Valoracion, Long> {
    boolean existsBySolicitudIdAndEvaluadorId(Long solicitudId, Long evaluadorId);
    long countByEvaluadoId(Long evaluadoId);

    @Query("SELECT COALESCE(AVG(v.puntuacion), 0.0) FROM Valoracion v WHERE v.evaluado.id = :usuarioId")
    Double obtenerMedia(@Param("usuarioId") Long usuarioId);
}