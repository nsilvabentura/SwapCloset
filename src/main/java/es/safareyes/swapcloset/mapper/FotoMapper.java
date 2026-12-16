package es.safareyes.swapcloset.mapper;

import es.safareyes.swapcloset.dto.response.FotoResponse;
import es.safareyes.swapcloset.entidad.FotoPrenda;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FotoMapper {

    // Una foto -> su DTO. La url se monta con el nombre del fichero guardado en disco
    @Mapping(target = "url", expression = "java(\"/api/v1/fotos/\" + foto.getId())")
    FotoResponse aFotoResponse(FotoPrenda foto);

    // Lista de fotos -> lista de DTOs (MapStruct usa el método de arriba para cada foto)
    List<FotoResponse> aFotoResponseLista(List<FotoPrenda> fotos);
}