package tn.fst.foyer.chambre.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client REST déclaratif : Feign génère l'implémentation.
 * name = nom Eureka : l'adresse d'une instance de foyer-service est choisie par Spring Cloud LoadBalancer.
 */
@FeignClient(name = "foyer-service", contextId = "blocClient", path = "/api/blocs")
public interface BlocClient {

    @GetMapping("/{idBloc}")
    BlocDto bloc(@PathVariable("idBloc") Long idBloc);
}
