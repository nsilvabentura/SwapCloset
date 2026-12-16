package es.safareyes.swapcloset.mapper;

import es.safareyes.swapcloset.dto.request.ActualizarPerfilRequest;
import es.safareyes.swapcloset.dto.response.EstiloDTO;
import es.safareyes.swapcloset.dto.response.MensajeResponse;
import es.safareyes.swapcloset.dto.response.NotificacionResponse;
import es.safareyes.swapcloset.dto.request.PrendaRequest;
import es.safareyes.swapcloset.dto.response.PrendaResponse;
import es.safareyes.swapcloset.dto.request.RegistroRequest;
import es.safareyes.swapcloset.dto.response.SolicitudResponse;
import es.safareyes.swapcloset.dto.response.UsuarioResponse;
import es.safareyes.swapcloset.dto.response.ValoracionResponse;
import es.safareyes.swapcloset.entidad.Estilo;
import es.safareyes.swapcloset.entidad.Mensaje;
import es.safareyes.swapcloset.entidad.Notificacion;
import es.safareyes.swapcloset.entidad.Prenda;
import es.safareyes.swapcloset.entidad.Solicitud;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.entidad.Valoracion;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

// uses = FotoMapper.class -> cuando haga falta convertir fotos, usa el otro mapper
// unmappedTargetPolicy = IGNORE -> los campos que no se rellenan aquí los pone el servicio
@Mapper(componentModel = "spring", uses = FotoMapper.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SwapMapper {

    // ---------- ESTILOS ----------

    EstiloDTO aEstiloDTO(Estilo estilo);

    // ---------- USUARIOS ----------

    // Registro: DTO -> entidad. La contraseña NO se copia porque el servicio la guarda cifrada
    @Mapping(target = "password", ignore = true)
    Usuario aUsuario(RegistroRequest datos);

    // Editar perfil: copia los datos del DTO encima del usuario que ya existe.
    // Si un campo viene null, no lo toca (se queda el valor que tenía)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void actualizarPerfil(ActualizarPerfilRequest datos, @MappingTarget Usuario usuario);

    // Perfil: entidad -> DTO. La media y el total de valoraciones los calcula el servicio y los pasa aquí
    @Mapping(target = "estilos", source = "usuario.estilos")
    @Mapping(target = "mediaValoraciones", source = "media")
    @Mapping(target = "totalValoraciones", source = "total")
    UsuarioResponse aUsuarioResponse(Usuario usuario, Double media, Long total);

    // Para la lista de estilos del perfil: de cada Estilo solo queremos el nombre
    default String aNombreEstilo(Estilo estilo) {
        return estilo.getNombre();
    }

    // ---------- PRENDAS ----------

    // Crear prenda: DTO -> entidad (la dueña y la categoría las pone el servicio)
    Prenda aPrenda(PrendaRequest datos);

    // Modificar prenda: copia los datos del DTO encima de la prenda que ya existe
    void actualizarPrenda(PrendaRequest datos, @MappingTarget Prenda prenda);

    // Prenda -> DTO. Los campos con otro nombre o "dentro de otro objeto" se indican con @Mapping
    @Mapping(target = "propietarioId", source = "propietario.id")
    @Mapping(target = "propietarioUsername", source = "propietario.username")
    @Mapping(target = "ciudad", source = "propietario.ciudad")
    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    PrendaResponse aPrendaResponse(Prenda prenda);

    // ---------- SOLICITUDES ----------

    @Mapping(target = "solicitanteId", source = "solicitante.id")
    @Mapping(target = "solicitanteUsername", source = "solicitante.username")
    @Mapping(target = "prendaSolicitadaId", source = "prendaSolicitada.id")
    @Mapping(target = "prendaSolicitadaTitulo", source = "prendaSolicitada.titulo")
    @Mapping(target = "prendaOfrecidaId", source = "prendaOfrecida.id")
    @Mapping(target = "prendaOfrecidaTitulo", source = "prendaOfrecida.titulo")
    SolicitudResponse aSolicitudResponse(Solicitud solicitud);

    // ---------- CHAT, VALORACIONES Y NOTIFICACIONES ----------

    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorUsername", source = "autor.username")
    MensajeResponse aMensajeResponse(Mensaje mensaje);

    @Mapping(target = "evaluadorUsername", source = "evaluador.username")
    ValoracionResponse aValoracionResponse(Valoracion valoracion);

    NotificacionResponse aNotificacionResponse(Notificacion notificacion);
}