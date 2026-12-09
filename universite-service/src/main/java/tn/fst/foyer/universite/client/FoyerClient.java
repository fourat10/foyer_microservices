package tn.fst.foyer.universite.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Client Feign de foyer-service, résolu par son nom Eureka et réparti par Spring Cloud LoadBalancer. */
@FeignClient(name = "foyer-service", contextId = "foyerClient", path = "/api/foyers")
public interface FoyerClient {

    @GetMapping("/{idFoyer}")
    FoyerDto foyer(@PathVariable("idFoyer") Long idFoyer);
}
