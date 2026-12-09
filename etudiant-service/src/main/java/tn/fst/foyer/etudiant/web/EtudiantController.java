package tn.fst.foyer.etudiant.web;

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
import tn.fst.foyer.etudiant.dto.EtudiantDtos.EtudiantRequest;
import tn.fst.foyer.etudiant.dto.EtudiantDtos.EtudiantResponse;
import tn.fst.foyer.etudiant.service.EtudiantService;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
@Tag(name = "Étudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public List<EtudiantResponse> lister() {
        return etudiantService.lister();
    }

    @GetMapping("/{idEtudiant}")
    public EtudiantResponse trouver(@PathVariable Long idEtudiant) {
        return etudiantService.trouver(idEtudiant);
    }

    @GetMapping("/cin/{cin}")
    @Operation(summary = "Trouver un étudiant par son CIN (utilisé par reservation-service)")
    public EtudiantResponse trouverParCin(@PathVariable String cin) {
        return etudiantService.trouverParCin(cin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse creer(@Valid @RequestBody EtudiantRequest requete) {
        return etudiantService.creer(requete);
    }

    @PutMapping("/{idEtudiant}")
    public EtudiantResponse modifier(@PathVariable Long idEtudiant, @Valid @RequestBody EtudiantRequest requete) {
        return etudiantService.modifier(idEtudiant, requete);
    }

    @DeleteMapping("/{idEtudiant}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long idEtudiant) {
        etudiantService.supprimer(idEtudiant);
    }
}
