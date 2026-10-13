package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.PrendaDTO;
import es.safareyes.swapcloset.entidad.Categoria;
import es.safareyes.swapcloset.entidad.Perfil;
import es.safareyes.swapcloset.entidad.Prenda;
import es.safareyes.swapcloset.repositorio.CategoriaRepositorio;
import es.safareyes.swapcloset.repositorio.PerfilRepositorio;
import es.safareyes.swapcloset.repositorio.PrendaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PrendaServicio {

    private final PrendaRepositorio prendaRepositorio;
    private final PerfilRepositorio perfilRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    @Transactional(readOnly = true)
    public List<PrendaDTO> obtenerTodas() {
        return prendaRepositorio.findAll().stream()
                .map(this::mapearADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrendaDTO> buscarPorCiudad(String ciudad) {
        return prendaRepositorio.buscarPrendasPorCiudad(ciudad).stream()
                .map(this::mapearADTO)
                .toList();
    }

    @Transactional
    public PrendaDTO crearPrenda(PrendaDTO dto) {
        Perfil perfil = perfilRepositorio.findById(dto.idPerfil())
                .orElseThrow(() -> new IllegalArgumentException("Perfil no encontrado"));
        Categoria categoria = categoriaRepositorio.findById(dto.idCategoria())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));

        Prenda prenda = Prenda.builder()
                .titulo(dto.titulo())
                .descripcion(dto.descripcion())
                .marca(dto.marca())
                .talla(dto.talla())
                .estadoUso(dto.estadoUso())
                .modalidad(dto.modalidad())
                .estadoPublicacion(dto.estadoPublicacion() != null ? dto.estadoPublicacion() : "DISPONIBLE")
                .perfil(perfil)
                .categoria(categoria)
                .build();

        Prenda guardada = prendaRepositorio.save(prenda);
        return mapearADTO(guardada);
    }

    private PrendaDTO mapearADTO(Prenda prenda) {
        return new PrendaDTO(
                prenda.getIdPrenda(),
                prenda.getTitulo(),
                prenda.getDescripcion(),
                prenda.getMarca(),
                prenda.getTalla(),
                prenda.getEstadoUso(),
                prenda.getModalidad(),
                prenda.getEstadoPublicacion(),
                prenda.getPerfil().getIdPerfil(),
                prenda.getCategoria().getIdCategoria()
        );
    }
}