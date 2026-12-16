package es.safareyes.swapcloset.servicio;

import es.safareyes.swapcloset.dto.response.AuthResponse;
import es.safareyes.swapcloset.dto.request.LoginRequest;
import es.safareyes.swapcloset.dto.request.RegistroRequest;
import es.safareyes.swapcloset.entidad.Rol;
import es.safareyes.swapcloset.entidad.Usuario;
import es.safareyes.swapcloset.excepcion.ConflictoException;
import es.safareyes.swapcloset.mapper.SwapMapper;
import es.safareyes.swapcloset.repositorio.UsuarioRepositorio;
import es.safareyes.swapcloset.seguridad.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SwapMapper mapper;

    @Transactional
    public AuthResponse registrar(RegistroRequest datos) {
        // 1. Comprobar que no existe ya ese usuario ni ese email (RN-01 -> 409)
        if (usuarioRepositorio.existsByUsernameIgnoreCase(datos.username())) {
            throw new ConflictoException("Ya existe un usuario con ese nombre de usuario");
        }
        if (usuarioRepositorio.existsByEmailIgnoreCase(datos.email())) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }

        // 2. Pasar el DTO a entidad con el mapper (la contraseña la ignora el mapper)
        Usuario nuevo = mapper.aUsuario(datos);

        // 3. Guardar la contraseña CIFRADA, nunca tal cual
        nuevo.setPassword(passwordEncoder.encode(datos.password()));

        // 4. Lo que decidimos nosotros: siempre rol USUARIO y activo
        //    (los ADMIN y MODERADOR se crean desde data.sql)
        nuevo.setRol(Rol.USUARIO);
        nuevo.setActivo(true);

        // 5. Los estilos llegan como ids: los buscamos en la BD
        nuevo.setEstilos(usuarioServicio.buscarEstilos(datos.estilosIds()));

        // 6. Guardar y devolver el token para que ya quede logueado
        Usuario guardado = usuarioRepositorio.save(nuevo);
        log.info("Nuevo usuario registrado: {}", guardado.getUsername());
        return crearRespuesta(guardado);
    }

    public AuthResponse login(LoginRequest datos) {
        // 1. Buscar al usuario. Si no existe -> 401
        Usuario usuario = usuarioRepositorio.findByUsername(datos.username())
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos"));

        // 2. Comprobar la contraseña: primero la que escribe el usuario, luego la cifrada de la BD
        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new BadCredentialsException("Usuario o contraseña incorrectos");
        }

        // 3. Si un moderador lo ha desactivado, no puede entrar
        if (!usuario.isEnabled()) {
            throw new DisabledException("Tu cuenta está desactivada");
        }

        log.info("Login correcto: {}", usuario.getUsername());
        return crearRespuesta(usuario);
    }

    // Genera el token y monta la respuesta (token + datos básicos para el Angular)
    private AuthResponse crearRespuesta(Usuario usuario) {
        String token = jwtUtil.generarToken(usuario.getUsername());
        return new AuthResponse(token, usuario.getId(), usuario.getUsername(), usuario.getRol().name());
    }
}