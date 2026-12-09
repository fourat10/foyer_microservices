package tn.fst.foyer.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Serveur de configuration centralisée.
 * Au démarrage, chaque microservice demande sa configuration : GET /{nom-du-service}/default.
 * Le serveur répond avec config-repo/application.yml (commun à tous) + config-repo/{nom-du-service}.yml.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
