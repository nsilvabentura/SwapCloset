package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.FotoPrenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FotoPrendaRepositorio extends JpaRepository<FotoPrenda, Long> {
    long countByPrendaId(Long prendaId);
    List<FotoPrenda> findByPrendaIdOrderByOrdenAsc(Long prendaId);
}