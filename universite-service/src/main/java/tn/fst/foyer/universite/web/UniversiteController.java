package tn.fst.foyer.universite.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.universite.dto.UniversiteDtos.UniversiteDetails;
import tn.fst.foyer.universite.dto.UniversiteDtos.UniversiteRequest;
import tn.fst.foyer.universite.dto.UniversiteDtos.UniversiteResponse;
import tn.fst.foyer.universite.service.UniversiteService;

import java.util.List;

@RestController
@RequestMapping("/api/universites")
@Tag(name = "Universités")
public class UniversiteController {

    private final UniversiteService universiteService;

    public UniversiteController(UniversiteService universiteService) {
        this.universiteService = universiteService;
    }

    @GetMapping
    public List<UniversiteResponse> lister() {
        return universiteService.lister();
    }

    @GetMapping("/{idUniversite}")
    public UniversiteResponse trouver(@PathVariable Long idUniversite) {
        return universiteService.trouver(idUniversite);
    }

    @GetMapping("/{idUniversite}/details")
    @Operation(summary = "Université et son foyer (répond même si foyer-service est en panne)")
    public UniversiteDetails details(@PathVariable Long idUniversite) {
        return universiteService.details(idUniversite);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UniversiteResponse creer(@Valid @RequestBody UniversiteRequest requete) {
        return universiteService.creer(requete);
    }

    @PutMapping("/{idUniversite}")
    public UniversiteResponse modifier(@PathVariable Long idUniversite, @Valid @RequestBody UniversiteRequest requete) {
        return universiteService.modifier(idUniversite, requete);
    }

    @DeleteMapping("/{idUniversite}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long idUniversite) {
        universiteService.supprimer(idUniversite);
    }

    @PutMapping("/{idUniversite}/foyer/{idFoyer}")
    @Operation(summary = "Affecter un foyer (vérifié dans foyer-service)")
    public UniversiteResponse affecterFoyer(@PathVariable Long idUniversite, @PathVariable Long idFoyer) {
        return universiteService.affecterFoyer(idUniversite, idFoyer);
    }

    @DeleteMapping("/{idUniversite}/foyer")
    @Operation(summary = "Retirer le foyer de l'université")
    public UniversiteResponse desaffecterFoyer(@PathVariable Long idUniversite) {
        return universiteService.desaffecterFoyer(idUniversite);
    }
}
