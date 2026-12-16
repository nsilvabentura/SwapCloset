package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.response.CategoriaResumenDTO;
import es.safareyes.swapcloset.dto.response.EstiloDTO;
import es.safareyes.swapcloset.servicio.CatalogoServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Catálogo", description = "Categorías y estilos (públicos)")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogoControlador {

    private final CatalogoServicio catalogoServicio;

    // GET /api/v1/categorias -> categorías con cuántas prendas disponibles tiene cada una
    @Operation(summary = "Listar categorías con su número de prendas disponibles")
    @GetMapping("/categorias")
    public List<CategoriaResumenDTO> listarCategorias() {
        return catalogoServicio.listarCategorias();
    }

    // GET /api/v1/estilos -> todos los estilos (casual, vintage...) para elegir en el perfil
    @Operation(summary = "Listar todos los estilos")
    @GetMapping("/estilos")
    public List<EstiloDTO> listarEstilos() {
        return catalogoServicio.listarEstilos();
    }
}