package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.almacenamiento.AlmacenamientoServicio;
import es.safareyes.swapcloset.dto.response.ArchivoDescarga;
import es.safareyes.swapcloset.dto.response.FotoResponse;
import es.safareyes.swapcloset.dto.request.PrendaRequest;
import es.safareyes.swapcloset.dto.response.PrendaResponse;
import es.safareyes.swapcloset.entidad.Categoria;
import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.EstadoSolicitud;
import es.safareyes.swapcloset.entidad.EstadoUso;
import es.safareyes.swapcloset.entidad.FotoPrenda;
import es.safareyes.swapcloset.entidad.Modalidad;
import es.safareyes.swapcloset.entidad.Prenda;
import es.safareyes.swapcloset.entidad.Rol;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.excepcion.AccesoDenegadoException;
import es.safareyes.swapcloset.excepcion.RecursoNoEncontradoException;
import es.safareyes.swapcloset.excepcion.ReglaNegocioException;
import es.safareyes.swapcloset.mapper.FotoMapper;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.CategoriaRepositorio;
import es.safareyes.swapcloset.repositorio.FotoPrendaRepositorio;
import es.safareyes.swapcloset.repositorio.PrendaRepositorio;
import es.safareyes.swapcloset.repositorio.PrendaSpecs;
import es.safareyes.swapcloset.repositorio.SolicitudRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrendaServicio {

    private static final int MAX_FOTOS = 5;

    private final PrendaRepositorio prendaRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final FotoPrendaRepositorio fotoPrendaRepositorio;
    private final SolicitudRepositorio solicitudRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final AlmacenamientoServicio almacenamientoServicio;
    private final SwapMapper mapper;
    private final FotoMapper fotoMapper;

    // ---------- CONSULTAR ----------

    // RF-03: catálogo con filtros opcionales y paginado
    @Transactional(readOnly = true)
    public Page<PrendaResponse> buscarCatalogo(Long categoriaId, String talla, EstadoUso estadoUso,
                                               Modalidad modalidad, String ciudad, Long estiloId, Pageable paginacion) {
        // Juntamos los filtros: los que lleguen null no se aplican
        Specification<Prenda> filtros = Specification.where(PrendaSpecs.soloDisponibles())
                .and(PrendaSpecs.deCategoria(categoriaId))
                .and(PrendaSpecs.deTalla(talla))
                .and(PrendaSpecs.deEstadoUso(estadoUso))
                .and(PrendaSpecs.deModalidad(modalidad))
                .and(PrendaSpecs.deCiudad(ciudad))
                .and(PrendaSpecs.deEstilo(estiloId));

        Page<Prenda> pagina = prendaRepositorio.findAll(filtros, paginacion);
        return pagina.map(mapper::aPrendaResponse);
    }

    @Transactional(readOnly = true)
    public PrendaResponse obtenerDetalle(Long id) {
        Prenda prenda = prendaRepositorio.findConDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la prenda con id " + id));
        return mapper.aPrendaResponse(prenda);
    }

    // ---------- CREAR, MODIFICAR, PUBLICAR Y RETIRAR ----------

    @Transactional
    public PrendaResponse crear(PrendaRequest datos) {
        Prenda prenda = mapper.aPrenda(datos);
        prenda.setPropietario(usuarioServicio.obtenerUsuarioActual());
        prenda.setCategoria(buscarCategoria(datos.categoriaId()));
        prenda.setEstadoPublicacion(EstadoPublicacion.BORRADOR); // RN-03: sin fotos, en borrador

        Prenda guardada = prendaRepositorio.save(prenda);
        log.info("Prenda creada: {} (id {})", guardada.getTitulo(), guardada.getId());
        return mapper.aPrendaResponse(guardada);
    }

    @Transactional
    public PrendaResponse actualizar(Long id, PrendaRequest datos) {
        Prenda prenda = obtenerPrendaPropia(id);
        mapper.actualizarPrenda(datos, prenda);
        prenda.setCategoria(buscarCategoria(datos.categoriaId()));

        prendaRepositorio.save(prenda);
        log.info("Prenda modificada: id {}", id);
        return mapper.aPrendaResponse(prenda);
    }

    // Publicar a mano (normalmente se publica sola al subir la primera foto)
    @Transactional
    public PrendaResponse publicar(Long id) {
        Prenda prenda = obtenerPrendaPropia(id);
        if (fotoPrendaRepositorio.countByPrendaId(id) == 0) {
            throw new ReglaNegocioException("Sube al menos una foto antes de publicar la prenda");
        }
        prenda.setEstadoPublicacion(EstadoPublicacion.DISPONIBLE);
        prendaRepositorio.save(prenda);
        return mapper.aPrendaResponse(prenda);
    }

    // RN-10: retirar = baja lógica. Puede la dueña o un moderador/admin
    @Transactional
    public void retirar(Long id) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Prenda prenda = buscarPrenda(id);

        boolean esDuena = prenda.getPropietario().getId().equals(yo.getId());
        boolean esModerador = yo.getRol() == Rol.MODERADOR || yo.getRol() == Rol.ADMIN;
        if (!esDuena && !esModerador) {
            throw new AccesoDenegadoException("No puedes retirar una prenda que no es tuya");
        }
        if (prenda.getEstadoPublicacion() == EstadoPublicacion.PRESTADA
                || prenda.getEstadoPublicacion() == EstadoPublicacion.RESERVADA) {
            throw new ReglaNegocioException("No se puede retirar una prenda reservada o prestada");
        }

        prenda.setEstadoPublicacion(EstadoPublicacion.RETIRADA);
        prendaRepositorio.save(prenda);

        // RN-10: sus solicitudes pendientes se cancelan
        solicitudRepositorio.cancelarPendientesDePrenda(id, EstadoSolicitud.PENDIENTE, EstadoSolicitud.CANCELADA);
        log.info("Prenda retirada: id {} por {}", id, yo.getUsername());
    }

    // ---------- FOTOS ----------

    @Transactional
    public FotoResponse subirFoto(Long prendaId, MultipartFile archivo) {
        Prenda prenda = obtenerPrendaPropia(prendaId);

        // RN-03: máximo 5 fotos
        long fotosActuales = fotoPrendaRepositorio.countByPrendaId(prendaId);
        if (fotosActuales >= MAX_FOTOS) {
            throw new ReglaNegocioException("Una prenda puede tener como máximo " + MAX_FOTOS + " fotos");
        }

        // Guardar el fichero en disco (comprueba tipo y extensión)
        String nombreEnDisco = almacenamientoServicio.guardar(archivo);

        // Guardar en la BD solo los datos de la foto
        FotoPrenda foto = new FotoPrenda();
        foto.setNombreOriginal(archivo.getOriginalFilename());
        foto.setClaveDisco(nombreEnDisco);
        foto.setTipoMime(almacenamientoServicio.tipoSegunExtension(nombreEnDisco));
        foto.setTamanoBytes(archivo.getSize());
        foto.setOrden((int) fotosActuales + 1);
        foto.setPrenda(prenda);
        fotoPrendaRepositorio.save(foto);

        // RN-03: con la primera foto, la prenda se publica sola
        if (prenda.getEstadoPublicacion() == EstadoPublicacion.BORRADOR) {
            prenda.setEstadoPublicacion(EstadoPublicacion.DISPONIBLE);
            prendaRepositorio.save(prenda);
            log.info("Prenda {} publicada al subir su primera foto", prendaId);
        }

        return fotoMapper.aFotoResponse(foto);
    }

    @Transactional
    public void eliminarFoto(Long prendaId, Long fotoId) {
        Prenda prenda = obtenerPrendaPropia(prendaId);
        FotoPrenda foto = fotoPrendaRepositorio.findById(fotoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la foto con id " + fotoId));
        if (!foto.getPrenda().getId().equals(prendaId)) {
            throw new RecursoNoEncontradoException("Esa foto no es de esta prenda");
        }

        // Borrar de la BD y también el fichero del disco
        fotoPrendaRepositorio.delete(foto);
        fotoPrendaRepositorio.flush();
        almacenamientoServicio.borrar(foto.getClaveDisco());

        // Volver a numerar las que quedan: 1, 2, 3...
        List<FotoPrenda> restantes = fotoPrendaRepositorio.findByPrendaIdOrderByOrdenAsc(prendaId);
        for (int i = 0; i < restantes.size(); i++) {
            restantes.get(i).setOrden(i + 1);
        }

        // RN-03: si se queda sin fotos, vuelve a borrador (no se ve en el catálogo)
        if (restantes.isEmpty() && prenda.getEstadoPublicacion() == EstadoPublicacion.DISPONIBLE) {
            prenda.setEstadoPublicacion(EstadoPublicacion.BORRADOR);
            prendaRepositorio.save(prenda);
        }
        log.info("Foto {} borrada de la prenda {}", fotoId, prendaId);
    }

    // GET /api/v1/fotos/{id}: devuelve el fichero y su tipo (image/jpeg...)
    @Transactional(readOnly = true)
    public ArchivoDescarga descargarFoto(Long fotoId) {
        FotoPrenda foto = fotoPrendaRepositorio.findById(fotoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la foto con id " + fotoId));
        Resource fichero = almacenamientoServicio.cargar(foto.getClaveDisco());
        return new ArchivoDescarga(fichero, foto.getTipoMime());
    }

    // ---------- MÉTODOS DE AYUDA ----------

    private Prenda buscarPrenda(Long id) {
        return prendaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la prenda con id " + id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + id));
    }

    // Regla de propiedad: solo la dueña puede tocar su prenda (403 si no)
    private Prenda obtenerPrendaPropia(Long id) {
        Usuario yo = usuarioServicio.obtenerUsuarioActual();
        Prenda prenda = buscarPrenda(id);
        if (!prenda.getPropietario().getId().equals(yo.getId())) {
            throw new AccesoDenegadoException("Esta prenda no es tuya");
        }
        return prenda;
    }
}