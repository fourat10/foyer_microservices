package tn.fst.foyer.universite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/** Universités ; chacune peut se voir affecter un foyer de foyer-service (vérifié par Feign). */
@SpringBootApplication
@EnableFeignClients
public class UniversiteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UniversiteServiceApplication.class, args);
    }
}
