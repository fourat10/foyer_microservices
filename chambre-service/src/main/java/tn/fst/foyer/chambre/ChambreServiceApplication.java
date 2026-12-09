package tn.fst.foyer.chambre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Chambres d'un bloc. Le bloc appartient à foyer-service : on ne garde que son id et on le vérifie par Feign.
 * Lancé en 2 instances (8093 et 8094) pour montrer l'équilibrage de charge.
 */
@SpringBootApplication
@EnableFeignClients
public class ChambreServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChambreServiceApplication.class, args);
    }
}
