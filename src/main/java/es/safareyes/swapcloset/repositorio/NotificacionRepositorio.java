package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Notificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionRepositorio extends JpaRepository<Notificacion, Long> {
    Page<Notificacion> findByDestinatarioIdOrderByCreadaEnDesc(Long destinatarioId, Pageable pageable);
    Page<Notificacion> findByDestinatarioIdAndLeidaOrderByCreadaEnDesc(Long destinatarioId, Boolean leida, Pageable pageable);
}