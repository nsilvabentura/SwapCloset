package es.safareyes.swapcloset.configuracion;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionSwagger {

    @Bean
    public OpenAPI configurarSwagger() {

        // 1. Título y descripción que salen arriba en la página de Swagger
        Info informacion = new Info()
                .title("SwapCloset API")
                .version("1.0")
                .description("API para intercambiar y prestar ropa");

        // 2. Le decimos a Swagger que usamos tokens JWT (así sale el botón "Authorize")
        SecurityScheme tokenJwt = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        // 3. Juntamos todo
        return new OpenAPI()
                .info(informacion)
                .components(new Components().addSecuritySchemes("tokenJwt", tokenJwt))
                .addSecurityItem(new SecurityRequirement().addList("tokenJwt"));
    }
}