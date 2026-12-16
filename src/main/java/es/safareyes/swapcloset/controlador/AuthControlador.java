package es.safareyes.swapcloset.controlador;

import es.safareyes.swapcloset.dto.response.AuthResponse;
import es.safareyes.swapcloset.dto.request.LoginRequest;
import es.safareyes.swapcloset.dto.request.RegistroRequest;
import es.safareyes.swapcloset.servicio.AuthServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Autenticación", description = "Registro y login")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthControlador {

    private final AuthServicio authServicio;

    // POST /api/v1/auth/registro -> crea el usuario y devuelve su token (201)
    @Operation(summary = "Registrarse (mínimo 16 años)")
    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        AuthResponse respuesta = authServicio.registrar(datos);
        URI ubicacion = URI.create("/api/v1/usuarios/" + respuesta.idUsuario());
        return ResponseEntity.created(ubicacion).body(respuesta);
    }

    // POST /api/v1/auth/login -> comprueba usuario y contraseña y devuelve el token (200)
    @Operation(summary = "Iniciar sesión y obtener el token")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authServicio.login(datos);
    }
}