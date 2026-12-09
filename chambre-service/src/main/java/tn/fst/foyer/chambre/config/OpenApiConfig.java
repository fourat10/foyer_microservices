package tn.fst.foyer.chambre.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger : http://localhost:8093/swagger-ui.html (direct) ou http://localhost:8222/swagger-ui.html (passerelle).
 * Le serveur "/" est relatif : les appels partent vers l'adresse qui affiche la documentation.
 * HTTP Basic n'est demandé que par la passerelle.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info().title("chambre-service").version("1.0.0").description("Chambres (appelle foyer-service pour vérifier les blocs)"))
                .servers(List.of(new Server().url("/")))
                .components(new Components().addSecuritySchemes("basicAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
