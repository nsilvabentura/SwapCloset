package es.safareyes.swapcloset.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class FiltroJwt extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioDetailsService usuarioDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // 1. Leemos la cabecera "Authorization" de la petición
        String cabecera = request.getHeader("Authorization");

        // 2. Si no trae token, la dejamos pasar tal cual (Spring decidirá si la ruta es pública o no)
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Quitamos el "Bearer " del principio y nos quedamos solo con el token
        String token = cabecera.replace("Bearer ", "");

        // 4. Si el token es bueno, buscamos al usuario y lo marcamos como logueado
        if (jwtUtil.esValido(token)) {
            String username = jwtUtil.extraerUsername(token);
            UserDetails usuario = usuarioDetailsService.loadUserByUsername(username);

            // Si un moderador lo ha desactivado, no le dejamos entrar
            if (usuario.isEnabled()) {
                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            }
        }

        // 5. Seguimos con la petición
        chain.doFilter(request, response);
    }
}