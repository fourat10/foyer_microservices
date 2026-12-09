package tn.fst.foyer.reservation.config;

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
 * Swagger : http://localhost:8096/swagger-ui.html (direct) ou http://localhost:8222/swagger-ui.html (passerelle).
 * Le serveur "/" est relatif : les appels partent vers l'adresse qui affiche la documentation.
 * HTTP Basic n'est demandé que par la passerelle.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info().title("reservation-service").version("1.0.0").description("Réservations en CQRS (Axon) : commandes, requêtes et historique des événements"))
                .servers(List.of(new Server().url("/")))
                .components(new Components().addSecuritySchemes("basicAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
