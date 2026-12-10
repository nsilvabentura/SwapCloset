package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.CategoriaResumenDTO;
import es.safareyes.swapcloset.dto.EstiloDTO;
import es.safareyes.swapcloset.servicio.CatalogoServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogoControlador {

    private final CatalogoServicio catalogoServicio;

    // GET /api/v1/categorias -> categorías con cuántas prendas disponibles tiene cada una
    @GetMapping("/categorias")
    public List<CategoriaResumenDTO> listarCategorias() {
        return catalogoServicio.listarCategorias();
    }

    // GET /api/v1/estilos -> todos los estilos (casual, vintage...) para elegir en el perfil
    @GetMapping("/estilos")
    public List<EstiloDTO> listarEstilos() {
        return catalogoServicio.listarEstilos();
    }
}