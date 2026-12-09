package tn.fst.foyer.etudiant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Étudiants, identifiés par leur CIN (8 chiffres) ; reservation-service les vérifie avant de réserver. */
@SpringBootApplication
public class EtudiantServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EtudiantServiceApplication.class, args);
    }
}
