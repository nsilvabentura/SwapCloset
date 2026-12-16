package es.safareyes.swapcloset.dto.response;

import org.springframework.core.io.Resource;

// Lo que necesita el controlador para devolver una foto: el fichero y su tipo (image/jpeg, image/png...)
public record ArchivoDescarga(Resource fichero, String tipoMime) {}