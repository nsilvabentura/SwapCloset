package es.safareyes.swapcloset.seguridad;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // para poder usar @PreAuthorize en los controladores
@RequiredArgsConstructor
public class ConfiguracionSeguridad {

    private final FiltroJwt filtroJwt;

    // Algoritmo para cifrar las contraseñas (en la BD nunca se guarda "123456" tal cual)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Reglas de quién puede entrar a cada ruta
    @Bean
    public SecurityFilterChain filtroDeSeguridad(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())   // API sin estado: no hace falta
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Si no traes token (o es malo) -> 401
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                .authorizeHttpRequests(auth -> auth
                        // 1. Público para todo el mundo: login, registro, Swagger y errores
                        .requestMatchers("/api/v1/auth/**", "/error").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll() // temporal: lo quitaremos al crear /api/v1/fotos

                        // 2. Solo lectura pública: ver el catálogo, categorías, estilos y fotos
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/prendas/**",
                                "/api/v1/categorias",
                                "/api/v1/estilos",
                                "/api/v1/fotos/**").permitAll()

                        // 3. Informes: solo administración y moderación
                        .requestMatchers("/api/v1/informes/**").hasAnyAuthority("ADMIN", "MODERADOR")

                        // 4. Todo lo demás: hay que estar logueado (da igual el rol)
                        .anyRequest().authenticated()
                )

                // El filtro JWT (el "portero") va ANTES que el filtro normal de Spring
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}