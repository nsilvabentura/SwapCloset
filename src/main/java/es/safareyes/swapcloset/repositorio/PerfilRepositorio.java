package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PerfilRepositorio extends JpaRepository<Perfil, Long> {}