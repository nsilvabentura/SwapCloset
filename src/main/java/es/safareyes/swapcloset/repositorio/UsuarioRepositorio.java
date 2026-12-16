package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.dto.response.RankingUsuarioProyeccion;
import es.safareyes.swapcloset.entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    // ---------- Q1: métodos derivados del nombre ----------

    // Login y filtro JWT: buscar al usuario por su nombre de usuario
    Optional<Usuario> findByUsername(String username);

    // Registro: ¿ya existe ese email o ese usuario? (da igual mayúsculas o minúsculas)
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);

    // ---------- Q2: JPQL con JOIN + COUNT + GROUP BY ----------

    // Perfiles afines: otras personas activas que comparten estilos conmigo,
    // ordenadas por cuántos estilos tenemos en común (más primero)
    @Query("SELECT u FROM Usuario u " +
            "JOIN u.estilos e " +
            "WHERE u.id <> :usuarioId AND u.activo = true " +
            "AND e.id IN (SELECT e2.id FROM Usuario u2 JOIN u2.estilos e2 WHERE u2.id = :usuarioId) " +
            "GROUP BY u.id " +
            "ORDER BY COUNT(e.id) DESC")
    List<Usuario> buscarAfines(@Param("usuarioId") Long usuarioId);

    // ---------- Q3: SQL nativo con funciones de PostgreSQL ----------

    // Ranking: las 5 personas que más prendas han publicado este mes
    @Query(value = """
            SELECT u.username AS username,
                   COUNT(p.id_prenda) AS publicaciones
            FROM usuarios u
            LEFT JOIN prendas p ON p.id_propietario = u.id_usuario
                               AND p.creado_en >= DATE_TRUNC('month', CURRENT_DATE)
            WHERE u.activo = TRUE
            GROUP BY u.username
            ORDER BY publicaciones DESC
            LIMIT 5
            """, nativeQuery = true)
    List<RankingUsuarioProyeccion> rankingDelMes();
}