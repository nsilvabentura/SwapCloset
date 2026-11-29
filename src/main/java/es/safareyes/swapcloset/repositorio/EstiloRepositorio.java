package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Estilo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstiloRepositorio extends JpaRepository<Estilo, Long> {}