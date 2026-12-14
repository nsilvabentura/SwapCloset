package es.safareyes.swapcloset.excepcion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    // 400 - Los datos del JSON no pasan las validaciones (@NotBlank, @Email...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problema = crearError(HttpStatus.BAD_REQUEST, "Datos no válidos", "Hay campos con errores");
        problema.setProperty("errores", errores);
        return problema;
    }

    // 401 - Usuario o contraseña incorrectos
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail manejarLoginIncorrecto(AuthenticationException ex) {
        return crearError(HttpStatus.UNAUTHORIZED, "No autenticado", "Usuario o contraseña incorrectos");
    }

    // 403 - Estás logueado pero no tienes permiso
    @ExceptionHandler({AccesoDenegadoException.class, AccessDeniedException.class})
    public ProblemDetail manejarAccesoDenegado(Exception ex) {
        return crearError(HttpStatus.FORBIDDEN, "Acceso denegado", ex.getMessage());
    }

    // 404 - No existe lo que buscas (una prenda, una solicitud...)
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return crearError(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    // 404 - La URL no existe
    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail manejarRutaNoExiste(NoResourceFoundException ex) {
        return crearError(HttpStatus.NOT_FOUND, "Ruta no encontrada", "Esa dirección no existe en la API");
    }

    // 409 - Algo repetido (email, usuario, solicitud duplicada...)
    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail manejarConflicto(ConflictoException ex) {
        return crearError(HttpStatus.CONFLICT, "Conflicto", ex.getMessage());
    }

    // 413 - La foto pesa más de 5 MB
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail manejarFicheroGrande(MaxUploadSizeExceededException ex) {
        return crearError(HttpStatus.PAYLOAD_TOO_LARGE, "Fichero demasiado grande", "El tamaño máximo es 5 MB");
        }

    // 415 - El fichero no es una imagen permitida
    @ExceptionHandler(FicheroNoValidoException.class)
    public ProblemDetail manejarFicheroNoValido(FicheroNoValidoException ex) {
        return crearError(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Fichero no permitido", ex.getMessage());
    }

    // 422 - La petición está bien escrita pero rompe una regla (prenda no disponible...)
    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioException ex) {
        return crearError(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida", ex.getMessage());
    }

    // 500 - Cualquier otro error que no hemos previsto
    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarErrorGeneral(Exception ex) {
        log.error("Error inesperado", ex);
        return crearError(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", "Ha ocurrido un error inesperado");
    }

    // Método de ayuda para no repetir lo mismo en cada handler
    private ProblemDetail crearError(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        problema.setProperty("timestamp", LocalDateTime.now());
        return problema;
    }
}