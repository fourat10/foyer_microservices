package tn.fst.foyer.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Passerelle API : point d'entrée unique (port 8222).
 * Les routes (config-repo/api-gateway.yml) envoient /api/** vers le bon service, par son nom Eureka (lb://...),
 * ce qui répartit aussi la charge entre ses instances. La sécurité est dans {@link SecurityConfig}.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
