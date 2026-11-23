package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.*;
import es.safareyes.swapcloset.entidad.*;
import es.safareyes.swapcloset.excepcion.ReglaNegocioException;
import es.safareyes.swapcloset.repositorio.*;
import es.safareyes.swapcloset.seguridad.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final EstiloRepositorio estiloRepositorio;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        if (usuarioRepositorio.existsByUsernameIgnoreCase(req.username())) {
            throw new ReglaNegocioException("El nombre de usuario ya está en uso");
        }
        if (usuarioRepositorio.existsByEmailIgnoreCase(req.email())) {
            throw new ReglaNegocioException("El email ya está registrado");
        }
        if (Period.between(req.fechaNacimiento(), LocalDate.now()).getYears() < 16) {
            throw new ReglaNegocioException("Debes tener al menos 16 años para registrarte");
        }

        List<Estilo> estilos = estiloRepositorio.findAllById(req.estilosIds());
        if (estilos.isEmpty()) {
            throw new ReglaNegocioException("Debes elegir al menos un estilo válido");
        }

        Usuario u = new Usuario();
        u.setUsername(req.username());
        u.setEmail(req.email());
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setNombre(req.nombre());
        u.setApellidos(req.apellidos());
        u.setCiudad(req.ciudad());
        u.setFechaNacimiento(req.fechaNacimiento());
        u.setBiografia(req.biografia());
        u.setTallaCamiseta(req.tallaCamiseta());
        u.setTallaPantalon(req.tallaPantalon());
        u.setTallaCalzado(req.tallaCalzado());
        u.setEstilos(new HashSet<>(estilos));

        Usuario guardado = usuarioRepositorio.save(u);
        String token = jwtUtil.generarToken(guardado.getUsername());
        return new AuthResponse(token, guardado.getId(), guardado.getUsername(), guardado.getRol().name());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
        );
        Usuario u = usuarioRepositorio.findByUsername(req.username())
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado"));

        String token = jwtUtil.generarToken(u.getUsername());
        return new AuthResponse(token, u.getId(), u.getUsername(), u.getRol().name());
    }
}