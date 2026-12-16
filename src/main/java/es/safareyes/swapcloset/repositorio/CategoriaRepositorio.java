package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.response.CategoriaResumenDTO;
import es.safareyes.swapcloset.entidad.Categoria;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

    // Q2 (JPQL con JOIN + COUNT + GROUP BY) y Q5 (proyección con SELECT new)
    // Devuelve cada categoría con cuántas prendas tiene en el estado que le pasemos (DISPONIBLE)
    @Query("SELECT new es.safareyes.swapcloset.dto.response.CategoriaResumenDTO(c.id, c.nombre, c.icono, c.color, COUNT(p.id)) " +
            "FROM Categoria c " +
            "LEFT JOIN Prenda p ON p.categoria = c AND p.estadoPublicacion = :estado " +
            "GROUP BY c.id, c.nombre, c.icono, c.color " +
            "ORDER BY c.nombre")
    List<CategoriaResumenDTO> listarConContador(@Param("estado") EstadoPublicacion estado);
}