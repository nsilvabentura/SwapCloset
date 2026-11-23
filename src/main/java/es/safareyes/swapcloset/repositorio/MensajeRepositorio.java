package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Mensaje;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensajeRepositorio extends JpaRepository<Mensaje, Long> {
    Page<Mensaje> findBySolicitudIdOrderByEnviadoEnAsc(Long solicitudId, Pageable pageable);
}