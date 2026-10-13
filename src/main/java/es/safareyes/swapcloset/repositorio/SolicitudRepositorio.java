package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SolicitudRepositorio extends JpaRepository<Solicitud, Long> {
    List<Solicitud> findByPerfilIdPerfil(Long idPerfil);
}