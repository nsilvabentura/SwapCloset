package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.FotoPrenda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FotoPrendaRepositorio extends JpaRepository<FotoPrenda, Long> {
    long countByPrendaId(Long prendaId);
    List<FotoPrenda> findByPrendaIdOrderByOrdenAsc(Long prendaId);
}