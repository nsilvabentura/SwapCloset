package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.response.CategoriaResumenDTO;
import es.safareyes.swapcloset.dto.response.EstiloDTO;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.Estilo;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.CategoriaRepositorio;
import es.safareyes.swapcloset.repositorio.EstiloRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogoServicio {

    private final CategoriaRepositorio categoriaRepositorio;
    private final EstiloRepositorio estiloRepositorio;
    private final SwapMapper mapper;

    // Categorías con su icono, su color y cuántas prendas DISPONIBLES tiene cada una
    @Transactional(readOnly = true)
    public List<CategoriaResumenDTO> listarCategorias() {
        return categoriaRepositorio.listarConContador(EstadoPublicacion.DISPONIBLE);
    }

    // Todos los estilos, convertidos de entidad a DTO
    @Transactional(readOnly = true)
    public List<EstiloDTO> listarEstilos() {
        List<Estilo> estilos = estiloRepositorio.findAll();
        List<EstiloDTO> resultado = new ArrayList<>();
        for (Estilo estilo : estilos) {
            resultado.add(mapper.aEstiloDTO(estilo));
        }
        return resultado;
    }
}