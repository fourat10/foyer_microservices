package tn.fst.foyer.reservation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "etudiant-service", path = "/api/etudiants")
public interface EtudiantClient {

    @GetMapping("/cin/{cin}")
    EtudiantDto parCin(@PathVariable("cin") String cin);
}
