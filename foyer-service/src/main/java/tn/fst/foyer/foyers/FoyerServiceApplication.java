package tn.fst.foyer.foyers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Foyers et blocs : un foyer est divisé en blocs, chaque bloc reçoit une partie de sa capacité. */
@SpringBootApplication
public class FoyerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoyerServiceApplication.class, args);
    }
}
