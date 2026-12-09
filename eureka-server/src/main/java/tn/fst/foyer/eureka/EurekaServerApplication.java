package tn.fst.foyer.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Annuaire des services (Service Discovery).
 * Chaque instance s'enregistre sous le nom de son application et envoie un battement de cœur toutes les 5 s ;
 * la passerelle et les clients Feign demandent ici les adresses des instances disponibles.
 * Tableau de bord : http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
