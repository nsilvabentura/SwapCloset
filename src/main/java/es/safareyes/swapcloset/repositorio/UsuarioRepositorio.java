package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);

    @Query("""
        SELECT u FROM Usuario u
        JOIN u.estilos e
        WHERE u.id <> :usuarioId AND u.activo = true
          AND e.id IN (SELECT e2.id FROM Usuario u2 JOIN u2.estilos e2 WHERE u2.id = :usuarioId)
        GROUP BY u.id
        ORDER BY COUNT(e.id) DESC
        """)
    List<Usuario> buscarUsuariosAfines(@Param("usuarioId") Long usuarioId);
}