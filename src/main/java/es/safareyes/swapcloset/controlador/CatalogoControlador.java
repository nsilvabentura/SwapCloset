package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.CategoriaResumenDTO;
import es.safareyes.swapcloset.dto.EstiloDTO;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.CategoriaRepositorio;
import es.safareyes.swapcloset.repositorio.EstiloRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogoControlador {

    private final CategoriaRepositorio categoriaRepositorio;
    private final EstiloRepositorio estiloRepositorio;
    private final SwapMapper mapper;

    @GetMapping("/categorias")
    public List<CategoriaResumenDTO> listarCategorias() {
        return categoriaRepositorio.listarConContador();
    }

    @GetMapping("/estilos")
    public List<EstiloDTO> listarEstilos() {
        return estiloRepositorio.findAll().stream().map(mapper::aEstiloDTO).toList();
    }
}