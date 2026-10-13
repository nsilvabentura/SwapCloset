package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Prenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PrendaRepositorio extends JpaRepository<Prenda, Long> {

    List<Prenda> findByEstadoPublicacionAndCategoriaIdCategoria(String estadoPublicacion, Long idCategoria);

    @Query("""
        SELECT p FROM Prenda p
        WHERE LOWER(p.perfil.ciudad) = LOWER(:ciudad)
          AND p.estadoPublicacion = 'DISPONIBLE'
    """)
    List<Prenda> buscarPrendasPorCiudad(@Param("ciudad") String ciudad);
}