package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.CategoriaResumenDTO;
import es.safareyes.swapcloset.entidad.Categoria;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

    @Query("""
        SELECT new es.safareyes.swapcloset.dto.CategoriaResumenDTO(
            c.id, c.nombre, c.icono, c.color, COUNT(p.id)
        )
        FROM Categoria c
        LEFT JOIN Prenda p ON p.categoria = c AND p.estadoPublicacion = es.safareyes.swapcloset.entidad.EstadoPublicacion.DISPONIBLE
        GROUP BY c.id, c.nombre, c.icono, c.color
        ORDER BY c.nombre ASC
        """)
    List<CategoriaResumenDTO> listarConContador();
}