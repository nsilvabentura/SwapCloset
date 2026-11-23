package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.*;
import es.safareyes.swapcloset.excepcion.*;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PrendaServicio {

    private final PrendaRepositorio prendaRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final FotoPrendaRepositorio fotoPrendaRepositorio;
    private final SolicitudRepositorio solicitudRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final SwapMapper mapper;

    @Value("${app.storage.dir:./uploads}")
    private String directorioSubidas;

    @Transactional(readOnly = true)
    public Page<PrendaResponse> buscarCatalogo(
            Long categoriaId, String talla, EstadoUso estadoUso,
            Modalidad modalidad, String ciudad, Long estiloId, Pageable pageable) {

        String filtroTalla = (talla == null) ? "" : talla;
        String filtroCiudad = (ciudad == null) ? "" : ciudad;

        return prendaRepositorio.buscarCatalogo(
                categoriaId, filtroTalla, estadoUso, modalidad, filtroCiudad, estiloId, pageable
        ).map(mapper::aPrendaResponse);
    }

    @Transactional(readOnly = true)
    public PrendaResponse obtenerDetalle(Long id) {
        Prenda p = prendaRepositorio.findConDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Prenda no encontrada"));
        return mapper.aPrendaResponse(p);
    }

    @Transactional
    public PrendaResponse crear(PrendaRequest req) {
        Usuario propietario = usuarioServicio.obtenerUsuarioActual();
        Categoria categoria = categoriaRepositorio.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));

        Prenda p = new Prenda();
        p.setTitulo(req.titulo());
        p.setDescripcion(req.descripcion());
        p.setMarca(req.marca());
        p.setTalla(req.talla());
        p.setEstadoUso(req.estadoUso());
        p.setModalidad(req.modalidad());
        p.setEstadoPublicacion(EstadoPublicacion.BORRADOR);
        p.setPropietario(propietario);
        p.setCategoria(categoria);

        return mapper.aPrendaResponse(prendaRepositorio.save(p));
    }

    @Transactional
    public PrendaResponse actualizar(Long id, PrendaRequest req) {
        Prenda p = obtenerPrendaPropia(id);
        Categoria categoria = categoriaRepositorio.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));

        p.setTitulo(req.titulo());
        p.setDescripcion(req.descripcion());
        p.setMarca(req.marca());
        p.setTalla(req.talla());
        p.setEstadoUso(req.estadoUso());
        p.setModalidad(req.modalidad());
        p.setCategoria(categoria);

        return mapper.aPrendaResponse(prendaRepositorio.save(p));
    }

    @Transactional
    public PrendaResponse publicar(Long id) {
        Prenda p = obtenerPrendaPropia(id);
        if (fotoPrendaRepositorio.countByPrendaId(id) == 0) {
            throw new ReglaNegocioException("Debes subir al menos una foto antes de publicar la prenda");
        }
        p.setEstadoPublicacion(EstadoPublicacion.DISPONIBLE);
        return mapper.aPrendaResponse(prendaRepositorio.save(p));
    }

    @Transactional
    public void retirar(Long id) {
        Prenda p = obtenerPrendaPropia(id);
        if (p.getEstadoPublicacion() == EstadoPublicacion.PRESTADA) {
            throw new ReglaNegocioException("No puedes retirar una prenda que está actualmente prestada");
        }
        p.setEstadoPublicacion(EstadoPublicacion.RETIRADA);
        prendaRepositorio.save(p);
        solicitudRepositorio.cancelarPendientesDePrenda(id);
    }

    @Transactional
    public FotoResponse subirFoto(Long prendaId, MultipartFile archivo) {
        Prenda p = obtenerPrendaPropia(prendaId);
        long totalActual = fotoPrendaRepositorio.countByPrendaId(prendaId);
        if (totalActual >= 5) {
            throw new ReglaNegocioException("Máximo 5 fotos por prenda");
        }

        String mime = archivo.getContentType();
        if (mime == null || !List.of("image/jpeg", "image/png", "image/webp").contains(mime)) {
            throw new ReglaNegocioException("Solo se permiten imágenes JPG, PNG o WEBP");
        }

        try {
            Path carpeta = Paths.get(directorioSubidas);
            Files.createDirectories(carpeta);

            String extension = mime.equals("image/png") ? ".png" : mime.equals("image/webp") ? ".webp" : ".jpg";
            String nombreDisco = UUID.randomUUID() + extension;
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombreDisco));

            FotoPrenda foto = new FotoPrenda();
            foto.setNombreOriginal(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : nombreDisco);
            foto.setClaveDisco(nombreDisco);
            foto.setTipoMime(mime);
            foto.setTamanoBytes(archivo.getSize());
            foto.setOrden((int) totalActual + 1);
            foto.setPrenda(p);

            return mapper.aFotoResponse(fotoPrendaRepositorio.save(foto));
        } catch (IOException e) {
            throw new ReglaNegocioException("Error al guardar la imagen en disco");
        }
    }

    @Transactional
    public void eliminarFoto(Long prendaId, Long fotoId) {
        obtenerPrendaPropia(prendaId);
        FotoPrenda foto = fotoPrendaRepositorio.findById(fotoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Foto no encontrada"));

        if (!foto.getPrenda().getId().equals(prendaId)) {
            throw new ReglaNegocioException("La foto no pertenece a esta prenda");
        }

        fotoPrendaRepositorio.delete(foto);
        fotoPrendaRepositorio.flush();

        // Reordenar del 1 al N
        List<FotoPrenda> restantes = fotoPrendaRepositorio.findByPrendaIdOrderByOrdenAsc(prendaId);
        for (int i = 0; i < restantes.size(); i++) {
            restantes.get(i).setOrden(i + 1);
        }
        fotoPrendaRepositorio.saveAll(restantes);
    }

    private Prenda obtenerPrendaPropia(Long id) {
        Usuario actual = usuarioServicio.obtenerUsuarioActual();
        Prenda p = prendaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Prenda no encontrada"));

        boolean esAdminOMod = actual.getRol() == Rol.ADMIN || actual.getRol() == Rol.MODERADOR;
        if (!p.getPropietario().getId().equals(actual.getId()) && !esAdminOMod) {
            throw new AccesoDenegadoException("No tienes permiso sobre esta prenda");
        }
        return p;
    }
}