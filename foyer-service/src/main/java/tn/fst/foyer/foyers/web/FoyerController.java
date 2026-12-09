package tn.fst.foyer.foyers.web;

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
import tn.fst.foyer.foyers.dto.FoyerDtos.BlocRequest;
import tn.fst.foyer.foyers.dto.FoyerDtos.BlocResponse;
import tn.fst.foyer.foyers.dto.FoyerDtos.FoyerRequest;
import tn.fst.foyer.foyers.dto.FoyerDtos.FoyerResponse;
import tn.fst.foyer.foyers.service.BlocService;
import tn.fst.foyer.foyers.service.FoyerService;

import java.util.List;

@RestController
@RequestMapping("/api/foyers")
@Tag(name = "Foyers")
public class FoyerController {

    private final FoyerService foyerService;
    private final BlocService blocService;

    public FoyerController(FoyerService foyerService, BlocService blocService) {
        this.foyerService = foyerService;
        this.blocService = blocService;
    }

    @GetMapping
    public List<FoyerResponse> lister() {
        return foyerService.lister();
    }

    @GetMapping("/{idFoyer}")
    public FoyerResponse trouver(@PathVariable Long idFoyer) {
        return foyerService.trouver(idFoyer);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoyerResponse creer(@Valid @RequestBody FoyerRequest requete) {
        return foyerService.creer(requete);
    }

    @PutMapping("/{idFoyer}")
    public FoyerResponse modifier(@PathVariable Long idFoyer, @Valid @RequestBody FoyerRequest requete) {
        return foyerService.modifier(idFoyer, requete);
    }

    @DeleteMapping("/{idFoyer}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long idFoyer) {
        foyerService.supprimer(idFoyer);
    }

    @GetMapping("/{idFoyer}/blocs")
    public List<BlocResponse> blocs(@PathVariable Long idFoyer) {
        return blocService.blocsDuFoyer(idFoyer);
    }

    @PostMapping("/{idFoyer}/blocs")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un bloc au foyer (la somme des capacités des blocs ne dépasse pas celle du foyer)")
    public BlocResponse ajouterBloc(@PathVariable Long idFoyer, @Valid @RequestBody BlocRequest requete) {
        return blocService.ajouter(idFoyer, requete);
    }
}
