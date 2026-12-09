package tn.fst.foyer.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Réservations en CQRS (Command Query Responsibility Segregation) avec Axon Framework :
 * - côté commande : ReservationAggregate valide les règles métier et produit des événements (stockés dans Axon Server) ;
 * - côté requête : ReservationProjection met à jour la vue MySQL à partir des événements et répond aux requêtes.
 * Avant de réserver, la chambre et l'étudiant sont vérifiés par des appels Feign protégés par Resilience4j.
 */
@SpringBootApplication
@EnableFeignClients
public class ReservationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationServiceApplication.class, args);
    }
}
