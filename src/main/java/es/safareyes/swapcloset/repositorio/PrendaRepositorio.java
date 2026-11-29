package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.PrendaTarjetaProyeccion;
import es.safareyes.swapcloset.entidad.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrendaRepositorio extends JpaRepository<Prenda, Long> {

    @EntityGraph(attributePaths = {"fotos", "propietario", "categoria"})
    Optional<Prenda> findConDetalleById(Long id);

    List<PrendaTarjetaProyeccion> findByPropietarioIdAndEstadoPublicacionNot(Long propietarioId, EstadoPublicacion estado);

    @Query("""
        SELECT DISTINCT p FROM Prenda p
        LEFT JOIN p.propietario u
        LEFT JOIN u.estilos e
        WHERE p.estadoPublicacion = es.safareyes.swapcloset.entidad.EstadoPublicacion.DISPONIBLE
          AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId)
          AND (:talla = '' OR UPPER(p.talla) = UPPER(:talla))
          AND (:estadoUso IS NULL OR p.estadoUso = :estadoUso)
          AND (:modalidad IS NULL OR p.modalidad = :modalidad)
          AND (:ciudad = '' OR LOWER(u.ciudad) = LOWER(:ciudad))
          AND (:estiloId IS NULL OR e.id = :estiloId)
        """)
    Page<Prenda> buscarCatalogo(
            @Param("categoriaId") Long categoriaId,
            @Param("talla") String talla,
            @Param("estadoUso") EstadoUso estadoUso,
            @Param("modalidad") Modalidad modalidad,
            @Param("ciudad") String ciudad,
            @Param("estiloId") Long estiloId,
            Pageable pageable
    );
}