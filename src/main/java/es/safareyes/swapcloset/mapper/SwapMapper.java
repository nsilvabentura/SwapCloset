package es.safareyes.swapcloset.mapper;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SwapMapper {

    EstiloDTO aEstiloDTO(Estilo estilo);

    @Mapping(target = "url", expression = "java(\"/uploads/\" + foto.getClaveDisco())")
    FotoResponse aFotoResponse(FotoPrenda foto);

    @Mapping(target = "propietarioId", source = "propietario.id")
    @Mapping(target = "propietarioUsername", source = "propietario.username")
    @Mapping(target = "ciudad", source = "propietario.ciudad")
    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    PrendaResponse aPrendaResponse(Prenda prenda);

    @Mapping(target = "solicitanteId", source = "solicitante.id")
    @Mapping(target = "solicitanteUsername", source = "solicitante.username")
    @Mapping(target = "prendaSolicitadaId", source = "prendaSolicitada.id")
    @Mapping(target = "prendaSolicitadaTitulo", source = "prendaSolicitada.titulo")
    @Mapping(target = "prendaOfrecidaId", source = "prendaOfrecida.id")
    @Mapping(target = "prendaOfrecidaTitulo", source = "prendaOfrecida.titulo")
    SolicitudResponse aSolicitudResponse(Solicitud solicitud);

    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorUsername", source = "autor.username")
    MensajeResponse aMensajeResponse(Mensaje mensaje);

    @Mapping(target = "evaluadorUsername", source = "evaluador.username")
    ValoracionResponse aValoracionResponse(Valoracion valoracion);

    @Mapping(target = "tipo", expression = "java(notificacion.getTipo().name())")
    NotificacionResponse aNotificacionResponse(Notificacion notificacion);
}