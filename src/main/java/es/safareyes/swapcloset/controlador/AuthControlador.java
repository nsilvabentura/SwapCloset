package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.AuthResponse;
import es.safareyes.swapcloset.dto.LoginRequest;
import es.safareyes.swapcloset.dto.RegistroRequest;
import es.safareyes.swapcloset.servicio.AuthServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthControlador {

    private final AuthServicio authServicio;

    // POST /api/v1/auth/registro -> crea el usuario y devuelve su token (201)
    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        AuthResponse respuesta = authServicio.registrar(datos);
        URI ubicacion = URI.create("/api/v1/usuarios/" + respuesta.idUsuario());
        return ResponseEntity.created(ubicacion).body(respuesta);
    }

    // POST /api/v1/auth/login -> comprueba usuario y contraseña y devuelve el token (200)
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authServicio.login(datos);
    }
}