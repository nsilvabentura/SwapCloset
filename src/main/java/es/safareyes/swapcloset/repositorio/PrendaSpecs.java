package es.safareyes.swapcloset.repositorio;

import es.safareyes.swapcloset.entidad.EstadoPublicacion;
import es.safareyes.swapcloset.entidad.EstadoUso;
import es.safareyes.swapcloset.entidad.Modalidad;
import es.safareyes.swapcloset.entidad.Prenda;
import org.springframework.data.jpa.domain.Specification;

// Q7: filtros del catálogo. Cada método es UN filtro.
// Si el usuario no manda ese filtro (llega null), el método devuelve null y Spring lo ignora.
public class PrendaSpecs {

    // Siempre: solo las prendas DISPONIBLES (las de BORRADOR o RETIRADA no salen en el catálogo)
    public static Specification<Prenda> soloDisponibles() {
        return (prenda, consulta, cb) -> cb.equal(prenda.get("estadoPublicacion"), EstadoPublicacion.DISPONIBLE);
    }

    // ?categoriaId=2
    public static Specification<Prenda> deCategoria(Long categoriaId) {
        return (prenda, consulta, cb) -> {
            if (categoriaId == null) {
                return null;
            }
            return cb.equal(prenda.get("categoria").get("id"), categoriaId);
        };
    }

    // ?talla=M (da igual mayúsculas o minúsculas)
    public static Specification<Prenda> deTalla(String talla) {
        return (prenda, consulta, cb) -> {
            if (talla == null || talla.isBlank()) {
                return null;
            }
            return cb.equal(cb.upper(prenda.get("talla")), talla.toUpperCase());
        };
    }

    // ?estadoUso=COMO_NUEVA
    public static Specification<Prenda> deEstadoUso(EstadoUso estadoUso) {
        return (prenda, consulta, cb) -> {
            if (estadoUso == null) {
                return null;
            }
            return cb.equal(prenda.get("estadoUso"), estadoUso);
        };
    }

    // ?modalidad=PRESTAMO
    public static Specification<Prenda> deModalidad(Modalidad modalidad) {
        return (prenda, consulta, cb) -> {
            if (modalidad == null) {
                return null;
            }
            return cb.equal(prenda.get("modalidad"), modalidad);
        };
    }

    // ?ciudad=Sevilla -> la ciudad de la dueña de la prenda
    public static Specification<Prenda> deCiudad(String ciudad) {
        return (prenda, consulta, cb) -> {
            if (ciudad == null || ciudad.isBlank()) {
                return null;
            }
            return cb.equal(cb.lower(prenda.get("propietario").get("ciudad")), ciudad.toLowerCase());
        };
    }

    // ?estiloId=3 -> prendas cuya dueña tiene ese estilo en su perfil
    public static Specification<Prenda> deEstilo(Long estiloId) {
        return (prenda, consulta, cb) -> {
            if (estiloId == null) {
                return null;
            }
            consulta.distinct(true); // para que una prenda no salga repetida
            return cb.equal(prenda.join("propietario").join("estilos").get("id"), estiloId);
        };
    }
}