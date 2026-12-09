package tn.fst.foyer.reservation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign de chambre-service. Avec 2 instances enregistrées dans Eureka,
 * Spring Cloud LoadBalancer les utilise à tour de rôle (round robin).
 */
@FeignClient(name = "chambre-service", path = "/api/chambres")
public interface ChambreClient {

    @GetMapping("/{idChambre}")
    ChambreDto chambre(@PathVariable("idChambre") Long idChambre);
}
