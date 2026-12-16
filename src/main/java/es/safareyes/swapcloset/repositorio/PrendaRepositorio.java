package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.response.PrendaTarjetaProyeccion;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.Prenda;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrendaRepositorio extends JpaRepository<Prenda, Long>, JpaSpecificationExecutor<Prenda> {

    // Q8 (evitar N+1): trae la prenda con sus fotos, su dueña y su categoría en UNA sola consulta
    @EntityGraph(attributePaths = {"fotos", "propietario", "categoria"})
    Optional<Prenda> findConDetalleById(Long id);

    // Q1 + Q5 (proyección por interfaz): el "armario" de una persona, sin las prendas en ese estado (RETIRADA)
    List<PrendaTarjetaProyeccion> findByPropietarioIdAndEstadoPublicacionNot(Long propietarioId, EstadoPublicacion estado);

    // Q1 + Q5: mis prendas en un estado concreto (para el desplegable de "qué ofrezco" en un intercambio: DISPONIBLE)
    List<PrendaTarjetaProyeccion> findByPropietarioIdAndEstadoPublicacion(Long propietarioId, EstadoPublicacion estado);
}