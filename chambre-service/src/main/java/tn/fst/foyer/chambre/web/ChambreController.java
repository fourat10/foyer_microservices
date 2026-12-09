package tn.fst.foyer.chambre.web;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.chambre.chaos.Chaos;
import tn.fst.foyer.chambre.dto.ChambreDtos.ChambreRequest;
import tn.fst.foyer.chambre.dto.ChambreDtos.ChambreResponse;
import tn.fst.foyer.chambre.entity.TypeChambre;
import tn.fst.foyer.chambre.service.ChambreService;

import java.util.List;

@RestController
@RequestMapping("/api/chambres")
@Tag(name = "Chambres")
public class ChambreController {

    private final ChambreService chambreService;
    private final Chaos chaos;

    public ChambreController(ChambreService chambreService, Chaos chaos) {
        this.chambreService = chambreService;
        this.chaos = chaos;
    }

    @GetMapping
    public List<ChambreResponse> lister(@RequestParam(required = false) Long idBloc,
                                        @RequestParam(required = false) TypeChambre type) {
        return chambreService.lister(idBloc, type);
    }

    @GetMapping("/{idChambre}")
    @Operation(summary = "Une chambre et sa capacité (utilisé par reservation-service ; soumis aux pannes simulées)")
    public ChambreResponse trouver(@PathVariable Long idChambre) {
        chaos.avantReponse();
        return chaos.corrompre(chambreService.trouver(idChambre));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une chambre (le bloc est vérifié auprès de foyer-service)")
    public ChambreResponse creer(@Valid @RequestBody ChambreRequest requete) {
        return chambreService.creer(requete);
    }

    @PutMapping("/{idChambre}")
    public ChambreResponse modifier(@PathVariable Long idChambre, @Valid @RequestBody ChambreRequest requete) {
        return chambreService.modifier(idChambre, requete);
    }

    @DeleteMapping("/{idChambre}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long idChambre) {
        chambreService.supprimer(idChambre);
    }
}
